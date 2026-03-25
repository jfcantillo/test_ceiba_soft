terraform {
  required_version = ">= 1.5.0"

  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 3.0"
    }
  }
}

provider "docker" {}

resource "docker_volume" "mongo_data" {
  name = "franchise_mongo_data"
}

resource "docker_image" "mongo" {
  name = "mongo:7.0"
}

resource "docker_container" "mongodb" {
  name  = "franchise-mongodb-iac"
  image = docker_image.mongo.image_id

  env = [
    "MONGO_INITDB_ROOT_USERNAME=root",
    "MONGO_INITDB_ROOT_PASSWORD=root",
    "MONGO_INITDB_DATABASE=franchise_db"
  ]

  ports {
    internal = 27017
    external = 27017
  }

  volumes {
    volume_name    = docker_volume.mongo_data.name
    container_path = "/data/db"
  }
}
