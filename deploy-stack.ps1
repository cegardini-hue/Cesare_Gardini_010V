param(
    [string]$RegistryUser = "cegardini-hue",
    [string]$Tag = "latest"
)

$env:DOCKERHUB_USER = $RegistryUser
$env:TAG = $Tag
docker stack deploy -c docker-stack.yml tienda
docker stack services tienda
