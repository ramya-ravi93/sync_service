echo "Setting up Postgres..."
podman-compose -f ./postgres/docker-compose.yaml up -d
echo "Postgres is now running at localhost:5432"


echo "Setting up kafka..."
podman-compose -f ./kafka/docker-compose.yaml up -d
echo "kafka setup done"