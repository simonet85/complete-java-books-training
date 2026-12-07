cd web
npm run build 2>&1 | sed -E 's#^Output location: .*\\web\\#Output location: #'
