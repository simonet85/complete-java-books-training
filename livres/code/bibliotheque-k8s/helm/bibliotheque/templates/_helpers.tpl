{{- define "bibliotheque.nom" -}}
{{- .Release.Name -}}
{{- end -}}

{{- define "bibliotheque.labels" -}}
app.kubernetes.io/name: {{ .Chart.Name }}
app.kubernetes.io/instance: {{ .Release.Name }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
helm.sh/chart: {{ printf "%s-%s" .Chart.Name .Chart.Version }}
{{- end -}}

{{- define "bibliotheque.selecteurs" -}}
app.kubernetes.io/name: {{ .Chart.Name }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end -}}

{{- define "bibliotheque.compte" -}}
{{- if .Values.rbac.create -}}
{{- .Values.rbac.serviceAccountName -}}
{{- else -}}
default
{{- end -}}
{{- end -}}
