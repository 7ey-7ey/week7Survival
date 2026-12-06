#!/bin/bash
# 双击即可：用命令行启动 Week 7 Survival Trial
cd "$(dirname "$0")"
LOG=run-log.txt
{
  echo "== $(date)"
  echo "== java 路径: $(command -v java)"
  java -version 2>&1
  echo "== /usr/libexec/java_home -V"
  /usr/libexec/java_home -V 2>&1
  echo "== 启动游戏"
} > "$LOG"
cat "$LOG"
java -jar Week7SurvivalTrial.jar 2>&1 | tee -a "$LOG"
echo "== 退出码 ${PIPESTATUS[0]}" | tee -a "$LOG"
