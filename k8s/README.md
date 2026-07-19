# producer-users Kubernetes locale

Questo manifest presume che nel namespace `users-api` siano già presenti Kafka e gli altri componenti della piattaforma.

## Build e push immagine

```bash
docker build -t producer-users:local .
docker tag producer-users:local ghcr.io/amarra74/producer-users:k8s-local
docker push ghcr.io/amarra74/producer-users:k8s-local
```

Il package GHCR deve essere pubblico oppure il cluster deve avere un `imagePullSecret`.

## Deploy

```bash
kubectl apply -f k8s/producer-users.yml
kubectl -n users-api get pods
kubectl -n users-api port-forward svc/producer-users 8082:8082
```
