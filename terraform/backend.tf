terraform {
  required_version = ">= 1.5.0"
  
  backend "s3" {
    bucket         = "clouddevops-tfstate-YOUR_NAME"  # Change this to your bucket name
    key            = "jenkins/terraform.tfstate"
    region         = "us-east-1"
    encrypt        = true
    dynamodb_table = "terraform-state-lock"  # Optional: for state locking
  }

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
  }
}

provider "aws" {
  region = var.aws_region
  
  default_tags {
    tags = {
      Project     = "CloudDevOpsProject"
      ManagedBy   = "Terraform"
      Environment = var.environment
    }
  }
}
