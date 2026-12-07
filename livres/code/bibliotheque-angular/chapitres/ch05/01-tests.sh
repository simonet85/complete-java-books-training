cd web
npm test -- --watch=false 2>&1 | sed -E 's#C:/[^ ]*/bibliotheque-angular/web#web#'
