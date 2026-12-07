echo "Pré-vol CORS, comme le ferait le navigateur depuis $DEV :"
curl -s -i -X OPTIONS "$API/livres" \
     -H "Origin: $DEV" \
     -H "Access-Control-Request-Method: GET" \
     -H "Access-Control-Request-Headers: authorization" \
| grep -iE "^HTTP/|^access-control"
