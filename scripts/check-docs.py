"""Check template links, agent entry points and version alignment."""
from pathlib import Path
import re
import sys

errors = []
for page in Path(".").rglob("*.md"):
    if set(page.parts) & {".engine", ".gradle", "target", "build", ".git", "node_modules", "lionengine"}:
        continue
    for target in re.findall(r'\]\(([^)# ]+)', page.read_text()):
        if "://" not in target and not (page.parent / target).exists():
            errors.append(f"{page} links to missing {target}")
for folder in (".", "game", "desktop", "android"):
    if (Path(folder) / "CLAUDE.md").read_text().strip() != "@AGENTS.md":
        errors.append(f"Missing agent import in {folder}")
for skill in Path(".claude/skills").glob("*/SKILL.md"):
    if not (Path(".agents/skills") / skill.parent.name / skill.name).exists():
        errors.append(f"Missing agent entry for {skill}")
version = re.search(r"<lionengine.version>([^<]+)", Path("pom.xml").read_text())[1]
for path in ("README.md", "AGENTS.md", "android/build.gradle.kts"):
    if version not in Path(path).read_text():
        errors.append(f"Check engine version in {path}")
pin = re.search(r"repository: b3dgs/lionengine\s+ref: (\w+)", Path(".github/actions/setup-build/action.yml").read_text())[1]
stamp = Path(".claude/skills/lionengine/ENGINE-REVISION")
if not stamp.is_file() or stamp.read_text().strip() != pin:
    errors.append(f"Run scripts/engine-pack.py: the agent pack is not the one of the pinned revision {pin}")
if pin not in Path("README.md").read_text():
    errors.append("Check engine revision in README.md")
if errors:
    sys.exit("\n".join(errors))
