param(
    [string]$AdvertiseAddress = "127.0.0.1"
)

docker swarm init --advertise-addr $AdvertiseAddress
docker node ls
