#!/bin/bash

# TechInsight AI Platform - Stop Script

echo "🛑 Stopping TechInsight AI Platform..."

# Stop all services
docker-compose down

echo "✅ All services stopped."
echo ""
echo "💡 To remove all data (WARNING: This will delete all data):"
echo "   docker-compose down -v"
echo ""
