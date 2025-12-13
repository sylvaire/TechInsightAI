#!/bin/bash

# TechInsight AI Platform Deployment Script
# Usage: ./deploy.sh [environment]
# environments: dev, prod

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Configuration
PROJECT_NAME="techinsight"
ENVIRONMENT=${1:-dev}
DOCKER_COMPOSE_FILE="docker-compose.yml"
DOCKER_COMPOSE_OVERRIDE="docker-compose.${ENVIRONMENT}.yml"
ENV_FILE=".env"

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Function to check if Docker is running
check_docker() {
    print_status "Checking Docker installation..."
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install Docker first."
        exit 1
    fi

    if ! docker info &> /dev/null; then
        print_error "Docker is not running. Please start Docker first."
        exit 1
    fi

    print_success "Docker is installed and running"
}

# Function to check if Docker Compose is available
check_docker_compose() {
    print_status "Checking Docker Compose..."
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose is not installed. Please install Docker Compose first."
        exit 1
    fi
    print_success "Docker Compose is available"
}

# Function to create necessary directories
create_directories() {
    print_status "Creating necessary directories..."
    mkdir -p logs/{backend,frontend,nginx}
    mkdir -p data/{postgres,redis,prometheus,grafana}
    mkdir -p backups
    mkdir -p config/{nginx,redis,postgresql,prometheus,grafana}
    print_success "Directories created"
}

# Function to setup environment file
setup_env() {
    print_status "Setting up environment configuration..."

    if [ ! -f "$ENV_FILE" ]; then
        if [ -f ".env.template" ]; then
            print_warning "Environment file not found. Copying from template..."
            cp .env.template .env
            print_warning "Please update .env file with your actual configuration values!"
        else
            print_error "No environment template found!"
            exit 1
        fi
    else
        print_success "Environment file exists"
    fi
}

# Function to build images
build_images() {
    print_status "Building Docker images for $ENVIRONMENT environment..."

    case $ENVIRONMENT in
        dev)
            print_status "Building images for development..."
            docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE build --no-cache
            ;;
        prod)
            print_status "Building images for production..."
            docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE build --no-cache --parallel
            ;;
        *)
            print_error "Unknown environment: $ENVIRONMENT"
            exit 1
            ;;
    esac

    print_success "Images built successfully"
}

# Function to deploy services
deploy_services() {
    print_status "Deploying services for $ENVIRONMENT environment..."

    case $ENVIRONMENT in
        dev)
            docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE up -d
            ;;
        prod)
            docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE up -d
            ;;
        *)
            print_error "Unknown environment: $ENVIRONMENT"
            exit 1
            ;;
    esac

    print_success "Services deployed successfully"
}

# Function to wait for services to be healthy
wait_for_services() {
    print_status "Waiting for services to be healthy..."

    max_attempts=60
    attempt=0

    while [ $attempt -lt $max_attempts ]; do
        attempt=$((attempt + 1))

        # Check backend health
        if curl -f -s http://localhost:8080/api/actuator/health > /dev/null 2>&1; then
            print_success "Backend is healthy"
            break
        fi

        print_status "Waiting for backend... (attempt $attempt/$max_attempts)"
        sleep 5
    done

    if [ $attempt -eq $max_attempts ]; then
        print_warning "Backend health check timed out"
    fi
}

# Function to show service status
show_status() {
    print_status "Service Status:"
    docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE ps

    print_status "Service URLs:"
    case $ENVIRONMENT in
        dev)
            echo "  Frontend (Dev): http://localhost:3000"
            echo "  Backend API: http://localhost:8080/api"
            echo "  pgAdmin: http://localhost:5050"
            echo "  Redis Commander: http://localhost:8081"
            echo "  MailHog: http://localhost:8025"
            ;;
        prod)
            echo "  Frontend: http://localhost"
            echo "  Backend API: http://localhost:8080/api"
            echo "  Grafana: http://localhost:3001"
            echo "  Prometheus: http://localhost:9090"
            ;;
    esac
}

# Function to show logs
show_logs() {
    print_status "Showing recent logs (press Ctrl+C to stop)..."
    case $ENVIRONMENT in
        dev)
            docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE logs -f
            ;;
        prod)
            docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE logs -f --tail=100
            ;;
    esac
}

# Function to stop services
stop_services() {
    print_status "Stopping all services..."
    docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE down
    print_success "Services stopped"
}

# Function to clean up
cleanup() {
    print_warning "This will remove all containers, networks, and volumes. Are you sure? (y/N)"
    read -r response
    if [[ "$response" =~ ^([yY][eE][sS]|[yY])$ ]]; then
        print_status "Cleaning up..."
        docker-compose -f $DOCKER_COMPOSE_FILE -f $DOCKER_COMPOSE_OVERRIDE down -v --remove-orphans
        docker system prune -f
        print_success "Cleanup completed"
    else
        print_status "Cleanup cancelled"
    fi
}

# Function to show help
show_help() {
    echo "TechInsight AI Platform Deployment Script"
    echo ""
    echo "Usage: $0 [COMMAND] [ENVIRONMENT]"
    echo ""
    echo "Commands:"
    echo "  deploy     Deploy services (default)"
    echo "  stop       Stop all services"
    echo "  restart    Restart services"
    echo "  status     Show service status"
    echo "  logs       Show service logs"
    echo "  cleanup    Remove all containers, networks, and volumes"
    echo "  help       Show this help message"
    echo ""
    echo "Environments:"
    echo "  dev        Development environment (default)"
    echo "  prod       Production environment"
    echo ""
    echo "Examples:"
    echo "  $0 deploy dev     # Deploy in development mode"
    echo "  $0 deploy prod    # Deploy in production mode"
    echo "  $0 logs dev       # Show development logs"
    echo "  $0 status prod    # Show production status"
}

# Main script logic
main() {
    COMMAND=${1:-deploy}
    ENVIRONMENT=${2:-dev}

    print_status "Starting TechInsight AI Platform deployment..."
    print_status "Environment: $ENVIRONMENT"
    print_status "Command: $COMMAND"
    echo ""

    case $COMMAND in
        deploy)
            check_docker
            check_docker_compose
            create_directories
            setup_env
            build_images
            deploy_services
            wait_for_services
            show_status
            print_success "Deployment completed successfully!"
            ;;
        stop)
            stop_services
            ;;
        restart)
            stop_services
            deploy_services
            show_status
            ;;
        status)
            show_status
            ;;
        logs)
            show_logs
            ;;
        cleanup)
            cleanup
            ;;
        help)
            show_help
            ;;
        *)
            print_error "Unknown command: $COMMAND"
            show_help
            exit 1
            ;;
    esac
}

# Run main function with all arguments
main "$@"
