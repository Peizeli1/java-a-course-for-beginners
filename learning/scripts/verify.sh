#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

python3 scripts/check_course.py

if ! javac -version >/dev/null 2>&1; then
  echo "未找到可用 JDK；请安装 JDK 21 后重新运行源码校验。" >&2
  exit 2
fi

rm -rf examples/target capstone/target
mkdir -p examples/target/classes capstone/target/classes capstone/target/test-classes

javac --release 21 -encoding UTF-8 -d examples/target/classes \
  $(find examples/src/main/java -name '*.java')

for source in $(find examples/src/main/java -name '*Demo.java'); do
  class_name="${source#examples/src/main/java/}"
  class_name="${class_name%.java}"
  class_name="${class_name//\//.}"
  java -cp examples/target/classes "$class_name" >/dev/null
done

javac --release 21 -encoding UTF-8 -d capstone/target/classes \
  $(find capstone/src/main/java -name '*.java')
javac --release 21 -encoding UTF-8 -cp capstone/target/classes \
  -d capstone/target/test-classes $(find capstone/src/test/java -name '*.java')
java -cp capstone/target/classes:capstone/target/test-classes \
  dev.javacourse.library.LibraryTest

echo "课程结构、示例运行与综合项目测试全部通过。"
