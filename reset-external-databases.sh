#!/bin/bash

# TODO: DELETE THIS SCRIPT LATER - TEMPORARY EXTERNAL DATABASE RESET
echo "🗑️  External Database Reset Script (TEMPORARY - DELETE LATER)"
echo "============================================================="

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

reset_postgresql() {
    echo -e "${BLUE}🐘 Resetting PostgreSQL database...${NC}"

    # PostgreSQL connection details (adjust as needed)
    POSTGRES_HOST=${POSTGRES_HOST:-localhost}
    POSTGRES_PORT=${POSTGRES_PORT:-5432}
    POSTGRES_DB=${POSTGRES_DB:-indchat_db}
    POSTGRES_USER=${POSTGRES_USER:-indchat_user}
    POSTGRES_PASSWORD=${POSTGRES_PASSWORD:-indchat_password}

    # Drop and recreate database
    PGPASSWORD=$POSTGRES_PASSWORD psql -h $POSTGRES_HOST -p $POSTGRES_PORT -U $POSTGRES_USER -d postgres -c "DROP DATABASE IF EXISTS $POSTGRES_DB;"
    PGPASSWORD=$POSTGRES_PASSWORD psql -h $POSTGRES_HOST -p $POSTGRES_PORT -U $POSTGRES_USER -d postgres -c "CREATE DATABASE $POSTGRES_DB;"

    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ PostgreSQL database reset successful${NC}"
    else
        echo -e "${RED}❌ PostgreSQL database reset failed${NC}"
    fi
}

reset_cassandra() {
    echo -e "${BLUE}🏛️  Resetting Cassandra keyspace...${NC}"

    # Cassandra connection details
    CASSANDRA_HOST=${CASSANDRA_HOST:-localhost}
    CASSANDRA_PORT=${CASSANDRA_PORT:-9042}
    KEYSPACE=${CASSANDRA_KEYSPACE:-indchat_messages}

    # Drop and recreate keyspace
    cqlsh $CASSANDRA_HOST $CASSANDRA_PORT -e "DROP KEYSPACE IF EXISTS $KEYSPACE;"
    cqlsh $CASSANDRA_HOST $CASSANDRA_PORT -e "CREATE KEYSPACE $KEYSPACE WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};"

    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ Cassandra keyspace reset successful${NC}"
    else
        echo -e "${RED}❌ Cassandra keyspace reset failed${NC}"
    fi
}

reset_redis() {
    echo -e "${BLUE}🔴 Resetting Redis cache...${NC}"

    # Redis connection details
    REDIS_HOST=${REDIS_HOST:-localhost}
    REDIS_PORT=${REDIS_PORT:-6379}

    # Flush all Redis data
    redis-cli -h $REDIS_HOST -p $REDIS_PORT FLUSHALL

    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✅ Redis cache cleared${NC}"
    else
        echo -e "${RED}❌ Redis cache clear failed${NC}"
    fi
}

show_usage() {
    echo "Usage: $0 [postgresql|cassandra|redis|all]"
    echo ""
    echo "Commands:"
    echo "  postgresql - Reset PostgreSQL database (auth-service, group-service)"
    echo "  cassandra  - Reset Cassandra keyspace (message-service)"
    echo "  redis      - Clear Redis cache (all services)"
    echo "  all        - Reset all external databases"
    echo ""
    echo "⚠️  WARNING: This will PERMANENTLY DELETE all data!"
    echo "📝 TODO: Remember to DELETE this script later!"
}

case $1 in
    "postgresql")
        echo -e "${YELLOW}⚠️  WARNING: This will PERMANENTLY DELETE PostgreSQL data!${NC}"
        echo "Are you sure? (y/N)"
        read -r confirmation
        if [[ $confirmation =~ ^[Yy]$ ]]; then
            reset_postgresql
        else
            echo "❌ Operation cancelled"
        fi
        ;;
    "cassandra")
        echo -e "${YELLOW}⚠️  WARNING: This will PERMANENTLY DELETE Cassandra data!${NC}"
        echo "Are you sure? (y/N)"
        read -r confirmation
        if [[ $confirmation =~ ^[Yy]$ ]]; then
            reset_cassandra
        else
            echo "❌ Operation cancelled"
        fi
        ;;
    "redis")
        echo -e "${YELLOW}⚠️  WARNING: This will CLEAR all Redis cache!${NC}"
        echo "Are you sure? (y/N)"
        read -r confirmation
        if [[ $confirmation =~ ^[Yy]$ ]]; then
            reset_redis
        else
            echo "❌ Operation cancelled"
        fi
        ;;
    "all")
        echo -e "${RED}🚨 WARNING: This will PERMANENTLY DELETE ALL DATABASE DATA!${NC}"
        echo "Are you absolutely sure? Type 'DELETE ALL DATA' to confirm:"
        read -r confirmation
        if [ "$confirmation" = "DELETE ALL DATA" ]; then
            echo ""
            echo "🔥 Resetting all external databases..."
            reset_postgresql
            echo ""
            reset_cassandra
            echo ""
            reset_redis
            echo ""
            echo -e "${GREEN}🎉 All databases reset completed${NC}"
        else
            echo "❌ Operation cancelled"
        fi
        ;;
    *)
        show_usage
        exit 1
        ;;
esac
