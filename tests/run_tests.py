#!/usr/bin/env python3
import subprocess
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "src" / "TaskManager.java"
OUT = ROOT / "out"
OUT.mkdir(exist_ok=True)
RESULTS = ROOT / "evidence" / "runs"
RESULTS.mkdir(parents=True, exist_ok=True)

def run_case(name, data, expected):
    result = subprocess.run(
        ["java", "-Dfile.encoding=UTF-8", "-cp", str(OUT), "TaskManager"],
        input=data, text=True, capture_output=True
    )
    output = result.stdout + result.stderr
    missing = [part for part in expected if part not in output]
    status = "PASS" if result.returncode == 0 and not missing else "FAIL"
    print(f"{name}: {status}")
    if missing:
        print("  Missing:", missing)
    (RESULTS / f"{name}.txt").write_text(
        f"INPUT:\n{data}\nRETURN CODE: {result.returncode}\nOUTPUT:\n{output}\n"
        f"EXPECTED FRAGMENTS: {expected}\nSTATUS: {status}\n", encoding="utf-8"
    )
    return status == "PASS"

subprocess.run(["javac", "--release", "17", "-encoding", "UTF-8", "-d", str(OUT), str(SRC)], check=True)
cases = [
    ("T01_add", "1\nBuy milk\n0\n", ["Задача добавлена. ID: 1", "Программа завершена."]),
    ("T02_list", "1\nBuy milk\n2\n0\n", ["1 | Buy milk | В работе"]),
    ("T03_done", "1\nBuy milk\n3\n1\n2\n0\n", ["Задача завершена.", "1 | Buy milk | Выполнена"]),
    ("T04_done_twice", "1\nBuy milk\n3\n1\n3\n1\n0\n", ["Задача уже выполнена."]),
    ("T05_remove", "1\nBuy milk\n4\n1\n2\n0\n", ["Задача удалена.", "Список задач пуст."]),
    ("T06_empty_list", "2\n0\n", ["Список задач пуст."]),
    ("T07_blank_task", "1\n   \n0\n", ["Название задачи не может быть пустым."]),
    ("T08_missing_id", "3\n99\n0\n", ["Задача не найдена."]),
    ("T09_unknown_menu", "x\n0\n", ["Некорректный ввод."]),
    ("T10_negative_id", "3\n-1\n0\n", ["Некорректный ввод."]),
    ("T11_stable_id", "1\nA\n1\nB\n4\n1\n1\nC\n2\n0\n", ["2 | B | В работе", "3 | C | В работе"]),
    ("T12_exit", "0\n", ["Программа завершена."]),
    ("T13_nonnumeric_id", "3\nabc\n0\n", ["Некорректный ввод."]),
    ("T14_zero_id", "4\n0\n0\n", ["Некорректный ввод."]),
]
passed = sum(run_case(n, d, e) for n, d, e in cases)
print(f"RESULT: {passed}/{len(cases)} passed")
if passed != len(cases):
    raise SystemExit(1)
