#!/bin/bash
# ==========================================================
# Deploy Sudoku App Docker container on an AWS EC2 instance
# Usage:
#   ./deploy-ec2.sh <EC2_PUBLIC_DNS> <ECR_REPO_URL>
# Example:
#   ./deploy-ec2.sh ec2-11-22-33-44.compute-1.amazonaws.com \
#   123456789012.dkr.ecr.us-east-1.amazonaws.com/sudoku-app:latest
# ==========================================================

EC2_DNS="$1"
ECR_URL="$2"

if [ -z "$EC2_DNS" ] || [ -z "$ECR_URL" ]; then
  echo "Usage: $0 <EC2_PUBLIC_DNS> <ECR_REPO_URL>"
  exit 1
fi

echo "Deploying Sudoku App to $EC2_DNS from $ECR_URL..."

# Step 1: Copy SSH key permissions if needed
chmod 400 my-key.pem  # Replace with your key name

# Step 2: SSH into EC2 and set up Docker
ssh -o StrictHostKeyChecking=no -i my-key.pem ec2-user@"$EC2_DNS" << EOF
  set -e

  echo "Updating packages..."
  sudo yum update -y

  echo "Installing Docker..."
  sudo amazon-linux-extras install docker -y
  sudo service docker start
  sudo usermod -a -G docker ec2-user

  echo "Logging into ECR..."
  aws ecr get-login-password --region us-east-1 | \
    docker login --username AWS --password-stdin ${ECR_URL%/*}

  echo "Pulling latest Sudoku App image..."
  docker pull $ECR_URL

  echo "Stopping any old containers..."
  docker stop sudoku-app || true
  docker rm sudoku-app || true

  echo "Running container on port 80..."
  docker run -d --name sudoku-app -p 80:8080 $ECR_URL

  echo "Deployment complete. App available at http://$EC2_DNS"
EOF