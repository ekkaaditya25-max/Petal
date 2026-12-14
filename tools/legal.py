"""Prepare canonical offline reading copies and check for stale legal assets."""
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app/src/main/assets/legal"
FILES = {
    "privacy.txt": "PRIVACY.md",
    "terms.txt": "TERMS.md",
    "data.txt": "DATA_SAFETY.md",
    "petal.txt": "LICENSE",
    "notices.txt": "THIRD_PARTY_NOTICES.md",
    "inter.txt": "licenses/Inter.txt",
    "noto.txt": "licenses/NotoSansSC.txt",
}


def sync(check):
    if not check:
        ASSETS.mkdir(parents=True, exist_ok=True)
    for asset, doc in FILES.items():
        source = (ROOT / doc).read_bytes()
        dest = ASSETS / asset
        if not check:
            dest.write_bytes(source)
        if not dest.is_file() or not source or source != dest.read_bytes():
            raise SystemExit(f"Outdated legal asset for {doc}. Run python3 tools/legal.py")
    print("Seven offline legal documents match their sources.")


if __name__ == "__main__":
    sync("--check" in sys.argv)
