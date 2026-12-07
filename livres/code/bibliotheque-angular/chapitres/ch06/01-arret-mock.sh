arreter_mock
echo "Mock arrêté. Le catalogue Angular n'a plus personne à qui parler :"
curl -s -o /dev/null -w "curl -> HTTP %{http_code}\n" "$API/livres" || true
