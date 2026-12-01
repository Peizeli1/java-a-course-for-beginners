#!/usr/bin/env python3
"""验证课程数量、连续性、结构、源码引用和本地相对链接，不访问网络。"""
from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
COURSES = ROOT / "courses"

# VALIDATION_RULES
EXPECTED_MODULES = [
    "01-getting-started.md",
    "02-control-flow-methods.md",
    "03-object-oriented.md",
    "04-core-types-collections.md",
    "05-exceptions-files-data.md",
    "06-functional-streams.md",
    "07-concurrency.md",
    "08-network-database.md",
    "09-engineering-quality.md",
    "10-advanced-java-jvm.md",
    "11-spring-web-applications.md",
    "12-capstone-production.md",
]


def fail(message: str) -> None:
    raise ValueError(message)


def validate_modules() -> None:
    actual = sorted(path.name for path in COURSES.glob("*.md"))
    if actual != EXPECTED_MODULES:
        fail(f"模块文件不匹配：期望 {EXPECTED_MODULES}，实际 {actual}")

    lesson_numbers = []
    for module_index, filename in enumerate(EXPECTED_MODULES, start=1):
        path = COURSES / filename
        text = path.read_text(encoding="utf-8")
        if text.startswith(f"# 模块 {module_index:02d}：") is False:
            fail(f"{filename} 模块编号或标题错误")
        lessons = re.findall(r"^## 第 (\d{2}) 课：(.+)$", text, re.MULTILINE)
        expected = [f"{number:02d}" for number in range(4 * module_index - 3, 4 * module_index + 1)]
        if [number for number, _ in lessons] != expected:
            fail(f"{filename} 应包含第 {expected} 课，实际 {lessons}")
        lesson_numbers.extend(int(number) for number, _ in lessons)
        bare_placeholders = re.findall(r"^\s*<!-- (LESSONS|CURRICULUM) -->\s*$", text, re.MULTILINE)
        if bare_placeholders:
            fail(f"{filename} 包含未替换占位符：{bare_placeholders}")
        for heading in ("## 模块练习", "## 自测清单"):
            if text.count(heading) != 1:
                fail(f"{filename} 缺少或重复 {heading}")
        for number, _ in lessons:
            lesson = re.split(rf"^## 第 {number} 课：", text, maxsplit=1, flags=re.MULTILINE)[1]
            lesson = re.split(r"^## |\Z", lesson, maxsplit=1, flags=re.MULTILINE)[0]
            for section in ("**目标**：", "**练习**：", "**常见误区**："):
                if section not in lesson:
                    fail(f"{filename} 第 {number} 课缺少 {section}")
            if len(lesson.strip()) < 250:
                fail(f"{filename} 第 {number} 课正文过短")
    if sorted(lesson_numbers) != list(range(1, 49)):
        fail("课程编号必须完整覆盖 01～48")


def strip_fenced_code(markdown: str) -> str:
    return re.sub(r"(?ms)^```[^\n]*\n.*?^```\s*$", "", markdown)


def validate_links() -> None:
    # 独立课程不得越出课程目录；fork 中可将父仓库指定为完整学习仓库。
    repo_root = ROOT.parent if ROOT.name == "learning" and (ROOT.parent / ".git").is_dir() else ROOT
    markdown_files = [ROOT / "README.md", *sorted(COURSES.glob("*.md")), ROOT / "capstone/README.md"]
    if repo_root != ROOT:
        markdown_files.append(repo_root / "README.md")
    notes = repo_root / "learning-notes/progress.md"
    if notes.is_file():
        markdown_files.append(notes)
    for file in markdown_files:
        text = strip_fenced_code(file.read_text(encoding="utf-8"))
        for target in re.findall(r"(?<!!)\[[^\]]+\]\(([^)]+)\)", text):
            clean_target = target.strip().strip("<>").split()[0]
            if clean_target.startswith(("https://", "http://", "mailto:", "#")):
                continue
            path_text = clean_target.split("#", 1)[0]
            if not path_text:
                continue
            linked_path = (file.parent / path_text).resolve()
            if not linked_path.is_relative_to(repo_root):
                fail(f"{file.relative_to(repo_root)} 的链接越出学习仓库：{clean_target}")
            if not linked_path.exists():
                fail(f"{file.relative_to(ROOT)} 的链接无效：{clean_target}")
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    if readme.count("<!-- CURRICULUM -->") != 1:
        fail("README 必须且只能保留一个课程目录锚点")
    if "本课程可自由用于个人学习与内部培训" not in readme:
        fail("README 缺少使用范围声明")


def validate_sources() -> None:
    for module in range(1, 11):
        matches = list((ROOT / "examples/src/main/java/dev/javacourse").glob(f"M{module:02d}*Demo.java"))
        if len(matches) != 1:
            fail(f"模块 {module:02d} 应有且仅有一个示例，实际 {matches}")
    capstone = ROOT / "capstone/src/main/java/dev/javacourse/library"
    required = {"Book.java", "BookCopy.java", "Isbn.java", "Library.java", "Loan.java"}
    if {path.name for path in capstone.glob("*.java")} != required:
        fail("综合项目领域源码不完整或含未登记文件")
    if not (ROOT / "capstone/src/test/java/dev/javacourse/library/LibraryTest.java").is_file():
        fail("综合项目缺少 LibraryTest")


# MAIN

def main() -> int:
    try:
        validate_modules()
        validate_links()
        validate_sources()
    except ValueError as error:
        print(f"课程校验失败：{error}", file=sys.stderr)
        return 1
    print("课程校验通过：12 模块、48 课、10 组示例、完整相对链接与综合项目源码。")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
