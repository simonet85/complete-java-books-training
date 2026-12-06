pid=$(pgrep java)
tr "\0" "\n" < /proc/$pid/environ | grep CATALOGUE
grep -E "^(Name|State|Threads|VmRSS)" /proc/$pid/status
readlink /proc/$pid/cwd
