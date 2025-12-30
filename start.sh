#!/bin/bash

# Quick start script for Database Management Application

echo "🚀 Starting Database Management Application..."
echo ""

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Docker is not installed. Please install Docker first."
    exit 1
fi

# Check if docker-compose is available
if command -v docker-compose &> /dev/null; then
    echo "📦 Using docker-compose..."
    docker-compose up --build
else
    echo "📦 Building Docker image..."
    docker build -t database-management-app .
    
    if [ $? -eq 0 ]; then
        echo "✅ Build successful!"
        echo ""
        echo "🏃 Running application..."
        
        # Create data directory for SQLite database
        mkdir -p data
        
        # Run the container
        docker run -d \
            -p 8080:8080 \
            -v "$(pwd)/data:/root" \
            --name dbmanager \
            database-management-app
        
        if [ $? -eq 0 ]; then
            echo ""
            echo "✅ Application started successfully!"
            echo ""
            echo "📊 Access the application at: http://localhost:8080/database-management-app"
            echo ""
            echo "🔐 Default credentials:"
            echo "   Username: admin"
            echo "   Password: admin123"
            echo ""
            echo "📝 To view logs: docker logs -f dbmanager"
            echo "🛑 To stop: docker stop dbmanager"
            echo "🗑️  To remove: docker rm dbmanager"
        else
            echo "❌ Failed to start container"
            exit 1
        fi
    else
        echo "❌ Build failed"
        exit 1
    fi
fi
