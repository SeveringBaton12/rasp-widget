"""Compare all APK entries after validating signatures. v2/v3 live outside ZIP entries."""
import os
from pathlib import Path
import subprocess
import sys
import zipfile


def contents(path):
    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "Android/Sdk"))
    subprocess.run([sdk / "build-tools/36.0.0/apksigner", "verify", "--print-certs", path], check=True)
    with zipfile.ZipFile(path) as apk:
        if len(set(apk.namelist())) != len(apk.namelist()):
            raise SystemExit("Повторяющиеся файлы в APK")
        return {name: apk.read(name) for name in apk.namelist()}


if __name__ == "__main__":
    local = contents("pairs-debug.apk")
    release = contents(sys.argv[1] if len(sys.argv) > 1 else "pairs-widget.apk")
    different = [name for name in local.keys() | release.keys() if local.get(name) != release.get(name)]
    if different:
        raise SystemExit("Различаются файлы: " + ", ".join(sorted(different)))
    print("Код, манифест и все ресурсы совпадают.")
