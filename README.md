# TP 33 : Déploiement d'une application Spring Boot sur Kubernetes

## Objectifs pédagogiques

À la fin de ce lab, l'étudiant est capable de :
- Conteneuriser une application Spring Boot avec Docker
- Créer les manifests Kubernetes de base : Deployment et Service
- Déployer l'application sur un cluster Kubernetes local (Minikube)
- Exposer l'API Spring Boot vers l'extérieur du cluster
- Vérifier le fonctionnement et observer les pods

## Pré-requis techniques

- Java 17 ou 21 installé
- Maven installé
- Docker installé et en fonctionnement
- Minikube ou autre cluster Kubernetes local (kind, k3d, etc.)
- kubectl configuré pour accéder au cluster

## Structure du projet

```
.
├── src/
│   └── main/
│       ├── java/com/example/demok8s/
│       │   ├── DemoK8sApplication.java      # Classe principale Spring Boot
│       │   └── api/
│       │       └── HelloController.java     # Contrôleur REST
│       └── resources/
│           └── application.properties        # Configuration de l'application
├── k8s-deployment.yaml                       # Manifest Kubernetes Deployment
├── k8s-service.yaml                          # Manifest Kubernetes Service
├── k8s-configmap.yaml                        # Manifest Kubernetes ConfigMap
├── Dockerfile                                # Image Docker
├── pom.xml                                   # Configuration Maven
└── README.md                                 # Ce fichier
```

## Étape 1 : Test local de l'application (optionnel)

Compiler et tester l'application localement :

```bash
# Compiler le projet
mvn clean package

# Lancer l'application
mvn spring-boot:run

# Dans un autre terminal, tester l'endpoint
curl http://localhost:8080/api/hello
```

Vous devriez recevoir une réponse JSON :
```json
{
  "message": "Hello from Spring Boot on Kubernetes",
  "status": "OK"
}
```

## Étape 2 : Construction de l'image Docker

### 2.1. Construire le JAR

```bash
mvn clean package -DskipTests
```

Le JAR se trouve dans `target/demo-k8s-0.0.1-SNAPSHOT.jar`

### 2.2. Construire l'image Docker

```bash
docker build -t demo-k8s:1.0.0 .
```

### 2.3. Test de l'image Docker (optionnel)

```bash
docker run -p 8080:8080 demo-k8s:1.0.0
```

Dans un autre terminal :
```bash
curl http://localhost:8080/api/hello
```

## Étape 3 : Préparation de Minikube

### 3.1. Démarrer Minikube

```bash
minikube start
```

### 3.2. Configurer Docker pour utiliser l'environnement Minikube

```bash
eval $(minikube docker-env)
```

### 3.3. Reconstruire l'image dans l'environnement Minikube

```bash
docker build -t demo-k8s:1.0.0 .
```

**Important :** L'image doit être construite après avoir exécuté `eval $(minikube docker-env)` pour que Minikube puisse la voir.

## Étape 4 : Création du namespace Kubernetes

```bash
kubectl create namespace lab-k8s
```

Vérifier la création :
```bash
kubectl get namespaces
```

## Étape 5 : Déploiement de l'application

### 5.1. Créer la ConfigMap (optionnel mais recommandé)

```bash
kubectl apply -f k8s-configmap.yaml
```

### 5.2. Créer le Deployment

```bash
kubectl apply -f k8s-deployment.yaml
```

### 5.3. Vérifier le déploiement

```bash
# Vérifier les pods
kubectl get pods -n lab-k8s

# Vérifier le deployment
kubectl describe deployment demo-k8s-deployment -n lab-k8s
```

Attendez que tous les pods soient en état `Running` et `Ready`.

## Étape 6 : Exposition du service

### 6.1. Créer le Service NodePort

```bash
kubectl apply -f k8s-service.yaml
```

### 6.2. Vérifier le service

```bash
kubectl get svc -n lab-k8s
```

Vous devriez voir le service `demo-k8s-service` avec le type `NodePort` et le port `30080`.

## Étape 7 : Test de l'API

### 7.1. Récupérer l'IP de Minikube

```bash
minikube ip
```

Exemple de sortie : `192.168.49.2`

### 7.2. Appeler l'API

Remplacer `<MINIKUBE_IP>` par l'IP obtenue :

```bash
curl http://<MINIKUBE_IP>:30080/api/hello
```

Exemple :
```bash
curl http://192.168.49.2:30080/api/hello
```

Vous devriez recevoir :
```json
{
  "message": "Hello from ConfigMap in Kubernetes",
  "status": "OK"
}
```

## Étape 8 : Observation et diagnostic

### 8.1. Lister les ressources

```bash
# Lister les pods
kubectl get pods -n lab-k8s

# Lister les services
kubectl get svc -n lab-k8s

# Lister les deployments
kubectl get deployments -n lab-k8s

# Lister les configmaps
kubectl get configmaps -n lab-k8s
```

### 8.2. Consulter les logs d'un pod

```bash
# Récupérer le nom d'un pod
kubectl get pods -n lab-k8s

# Consulter les logs (remplacer <POD_NAME> par le nom réel)
kubectl logs <POD_NAME> -n lab-k8s

# Suivre les logs en temps réel
kubectl logs -f <POD_NAME> -n lab-k8s
```

### 8.3. Décrire une ressource

```bash
kubectl describe pod <POD_NAME> -n lab-k8s
kubectl describe deployment demo-k8s-deployment -n lab-k8s
kubectl describe service demo-k8s-service -n lab-k8s
```

### 8.4. Accès depuis un pod dans le cluster (optionnel)

```bash
# Créer un pod temporaire pour tester la communication interne
kubectl run curl-pod -n lab-k8s --image=alpine/curl -it -- sh

# Dans le pod, tester l'endpoint
curl http://demo-k8s-service:8080/api/hello

# Sortir du pod
exit

# Supprimer le pod de test
kubectl delete pod curl-pod -n lab-k8s
```

## Étape 9 : Nettoyage

Pour nettoyer toutes les ressources créées :

```bash
# Supprimer les ressources individuellement
kubectl delete -f k8s-service.yaml
kubectl delete -f k8s-deployment.yaml
kubectl delete -f k8s-configmap.yaml

# Ou supprimer le namespace entier (supprime tout ce qu'il contient)
kubectl delete namespace lab-k8s
```

Pour arrêter Minikube :

```bash
minikube stop
```

Pour arrêter et supprimer Minikube complètement :

```bash
minikube delete
```

## Commandes utiles

### Redémarrer un pod

```bash
kubectl delete pod <POD_NAME> -n lab-k8s
# Le Deployment recréera automatiquement le pod
```

### Mettre à jour une ConfigMap

```bash
# Éditer la ConfigMap
kubectl edit configmap demo-k8s-config -n lab-k8s

# Redémarrer les pods pour appliquer les changements
kubectl rollout restart deployment demo-k8s-deployment -n lab-k8s
```

### Mettre à l'échelle le Deployment

```bash
# Augmenter le nombre de réplicas à 3
kubectl scale deployment demo-k8s-deployment --replicas=3 -n lab-k8s
```

## Pistes d'extension

- Ajouter un Ingress pour exposer l'application avec un nom de domaine local
- Intégrer ce déploiement dans un pipeline CI/CD (GitHub Actions, GitLab CI...)
- Ajouter un deuxième microservice et tester la communication entre services
- Utiliser des Secrets Kubernetes pour gérer des données sensibles
- Implémenter un Health Check custom avec Spring Boot Actuator
- Ajouter des ressources (CPU/Memory) aux conteneurs

## Dépannage

### Les pods ne démarrent pas

```bash
# Vérifier les événements
kubectl get events -n lab-k8s --sort-by='.lastTimestamp'

# Décrire un pod pour voir les erreurs
kubectl describe pod <POD_NAME> -n lab-k8s
```

### L'image n'est pas trouvée

Vérifiez que vous avez bien exécuté `eval $(minikube docker-env)` avant de construire l'image.

### Le service n'est pas accessible

Vérifiez que :
1. Les pods sont en état `Running` et `Ready`
2. Le service utilise les bons labels dans le selector
3. Le port NodePort est bien dans la plage 30000-32767
4. Minikube est bien démarré (`minikube status`)
