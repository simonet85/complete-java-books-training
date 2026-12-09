jfr print --json --events jdk.ExecutionSample target/jfr/cpu.jfr > target/jfr/cpu.json
jfr print --json --events jdk.ObjectAllocationSample target/jfr/alloc.jfr > target/jfr/alloc.json
PYTHONIOENCODING=utf-8 python outils/analyser_jfr.py target/jfr/cpu.json target/jfr/alloc.json
