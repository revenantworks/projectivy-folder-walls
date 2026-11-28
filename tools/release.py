"""Build a signed release APK on the maintainer's Windows machine.

    python tools/release.py            # build app/build/outputs/apk/release/app-release.apk
    python tools/release.py --new-key  # one time: create the release keystore

The keystore lives outside the repo at %USERPROFILE%\\.android\\revenantworks-release.jks.
Its password is in Windows Credential Manager under the generic name below; it is never
printed or written to disk. Gradle reads both from environment variables (app/build.gradle.kts).
Standard library only.
"""
import ctypes
import ctypes.wintypes as wt
import os
import secrets
import subprocess
import sys
from pathlib import Path

CRED_NAME = "revenantworks/android-release-keystore"
KEYSTORE = Path(os.environ["USERPROFILE"]) / ".android" / "revenantworks-release.jks"
ALIAS = "revenantworks"
ROOT = Path(__file__).resolve().parent.parent
CRED_TYPE_GENERIC = 1
CRED_PERSIST_LOCAL_MACHINE = 2


class CREDENTIAL(ctypes.Structure):
    _fields_ = [("Flags", wt.DWORD), ("Type", wt.DWORD), ("TargetName", wt.LPWSTR),
                ("Comment", wt.LPWSTR), ("LastWritten", wt.FILETIME),
                ("CredentialBlobSize", wt.DWORD), ("CredentialBlob", ctypes.POINTER(ctypes.c_char)),
                ("Persist", wt.DWORD), ("AttributeCount", wt.DWORD), ("Attributes", ctypes.c_void_p),
                ("TargetAlias", wt.LPWSTR), ("UserName", wt.LPWSTR)]


advapi = ctypes.WinDLL("advapi32", use_last_error=True)


def cred_write(secret: str) -> None:
    blob = secret.encode("utf-16-le")
    buf = ctypes.create_string_buffer(blob, len(blob))
    c = CREDENTIAL(Type=CRED_TYPE_GENERIC, TargetName=CRED_NAME, CredentialBlobSize=len(blob),
                   CredentialBlob=ctypes.cast(buf, ctypes.POINTER(ctypes.c_char)),
                   Persist=CRED_PERSIST_LOCAL_MACHINE, UserName=ALIAS)
    if not advapi.CredWriteW(ctypes.byref(c), 0):
        raise OSError(ctypes.get_last_error(), "CredWriteW failed")


def cred_read() -> str:
    p = ctypes.POINTER(CREDENTIAL)()
    if not advapi.CredReadW(CRED_NAME, CRED_TYPE_GENERIC, 0, ctypes.byref(p)):
        raise SystemExit(f"No credential '{CRED_NAME}'. Run with --new-key once.")
    try:
        c = p.contents
        return ctypes.string_at(c.CredentialBlob, c.CredentialBlobSize).decode("utf-16-le")
    finally:
        advapi.CredFree(p)


def keytool() -> str:
    java_home = os.environ.get("JAVA_HOME")
    if java_home and (Path(java_home) / "bin" / "keytool.exe").exists():
        return str(Path(java_home) / "bin" / "keytool.exe")
    return "keytool"


def new_key() -> None:
    if KEYSTORE.exists():
        raise SystemExit(f"{KEYSTORE.name} already exists; refusing to replace a release key.")
    KEYSTORE.parent.mkdir(parents=True, exist_ok=True)
    pw = secrets.token_urlsafe(32)
    env = dict(os.environ, RW_KS_PW=pw)
    subprocess.run([keytool(), "-genkeypair", "-keystore", str(KEYSTORE), "-alias", ALIAS,
                    "-keyalg", "RSA", "-keysize", "4096", "-validity", "36500",
                    "-storepass:env", "RW_KS_PW", "-keypass:env", "RW_KS_PW",
                    "-dname", "CN=Revenantworks"], env=env, check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    cred_write(pw)
    print(f"Created {KEYSTORE.name}; password stored in Credential Manager as {CRED_NAME}.")
    print("Back up the keystore file: without it, updates need an uninstall.")


def build() -> int:
    env = dict(os.environ, RW_KEYSTORE=str(KEYSTORE), RW_KEYSTORE_PASSWORD=cred_read(),
               RW_KEY_ALIAS=ALIAS)
    gradlew = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    return subprocess.run([str(gradlew), "--no-daemon", "-q", "assembleRelease"], cwd=ROOT,
                          env=env).returncode


if __name__ == "__main__":
    if "--new-key" in sys.argv:
        new_key()
    else:
        sys.exit(build())
