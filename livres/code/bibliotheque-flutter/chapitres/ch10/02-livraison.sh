flutter build web --release \
    --dart-define=API_BASE_URL=http://127.0.0.1:8093 \
    --dart-define=ACTIVER_SEMANTIQUE=true
du -sh build/web
ls -l build/web/main.dart.js
