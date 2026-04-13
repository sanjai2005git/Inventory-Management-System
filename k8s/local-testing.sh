# Local Kubernetes Testing with Minikube

# 1. Start Minikube
minikube start

# 2. Set Docker environment
eval $(minikube docker-env)

# 3. Build Docker image locally
docker build -t inventory-management:latest .

# 4. Apply Kubernetes configurations
kubectl apply -f k8s/deployment.yaml

# 5. Check deployment status
kubectl get pods

# 6. Get service URL
minikube service inventory-management-service --url

# 7. View logs
kubectl logs -l app=inventory-management

# 8. Scale deployment
kubectl scale deployment inventory-management-deployment --replicas=5

# 9. Delete resources
kubectl delete -f k8s/

# ========================================
# Alternative: Use Docker Desktop Kubernetes
# ========================================

# 1. Enable Kubernetes in Docker Desktop settings

# 2. Build and load image to Docker Desktop
docker build -t inventory-management:latest .
docker tag inventory-management:latest inventory-management:latest

# 3. Apply configurations
kubectl apply -f k8s/

# 4. Check pods
kubectl get pods -w

# 5. Access the service
kubectl port-forward service/inventory-management-service 8080:80
