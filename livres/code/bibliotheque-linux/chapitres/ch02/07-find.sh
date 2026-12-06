find ~ -name "*.csv"
find /etc -name "*.conf" -newer /etc/hostname 2>/dev/null | head -3
find ~ -type f -size +2k
