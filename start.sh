#!/bin/bash

# TechInsight AI Platform - Quick Start Script

set -e

echo "🚀 Starting TechInsight AI Platform..."

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    exit 1
fi

# Check if Docker Compose is installed
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi

# Create .env file if it doesn't exist
if [ ! -f .env ]; then
    echo "📝 Creating .env file from .env.example..."
    cp .env.example .env
    echo "⚠️  Please edit .env file and add your OpenAI API Key!"
    echo "   Get your key from: https://platform.openai.com/api-keys"
    read -p "Press Enter to continue after updating .env file..."
fi

# Build and start services
echo "🏗️  Building and starting services..."
docker-compose up -d --build

# Wait for services to be healthy
echo "⏳ Waiting for services to be ready..."
sleep 10

# Check service status
echo ""
echo "✅ Services Status:"
docker-compose ps

echo ""
echo "🎉 TechInsight AI Platform is running!"
echo ""
echo "📍 Access URLs:"
echo "   • Frontend: http://localhost:3000"
echo "   • Backend API: http://localhost:8080/api"
echo "   • API Documentation: http://localhost:8080/api/doc.html"
echo ""
echo "📚 Useful Commands:"
echo "   • View logs: docker-compose logs -f"
echo "   • Stop services: docker-compose down"
echo "   • Restart: docker-compose restart"
echo ""
echo "💡 Tip: Check backend logs with: docker-compose logs -f backend"
echo ""
