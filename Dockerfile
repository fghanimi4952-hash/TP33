# Utilisation d'une image Java 17 Alpine (image légère)
FROM eclipse-temurin:17-jdk-alpine

# Définition du répertoire de travail dans le conteneur
WORKDIR /app

# Copie du JAR de l'application dans le conteneur
# Le nom du JAR doit correspondre à celui généré par Maven
COPY target/demo-k8s-0.0.1-SNAPSHOT.jar app.jar

# Exposition du port 8080 (port sur lequel Spring Boot écoute)
EXPOSE 8080

# Commande pour lancer l'application au démarrage du conteneur
ENTRYPOINT ["java","-jar","app.jar"]
