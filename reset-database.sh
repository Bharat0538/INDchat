#!/bin/bash

# TODO: DELETE THIS SCRIPT LATER - TEMPORARY DATABASE RESET CONTROL
echo "🗑️  Database Reset Control Script (TEMPORARY - DELETE LATER)"
echo "============================================================"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

show_usage() {
    echo "Usage: $0 [enable|disable|status]"
    echo ""
    echo "Commands:"
    echo "  enable   - Enable database reset on service startup (adds dev profile)"
    echo "  disable  - Disable database reset (removes dev profile)"
    echo "  status   - Show current database reset status"
    echo ""
    echo "⚠️  WARNING: This will CLEAR ALL DATA in databases on service startup!"
    echo "📝 TODO: Remember to DELETE this script and reset components later!"
}

update_application_yml() {
    local service_dir=$1
    local action=$2
    local yml_file="$service_dir/src/main/resources/application.yml"

    if [ ! -f "$yml_file" ]; then
        echo "❌ Application.yml not found: $yml_file"
        return 1
    fi

    if [ "$action" = "enable" ]; then
        # Add dev profile if not already present
        if ! grep -q "active: dev" "$yml_file"; then
            # Check if profiles section exists
            if grep -q "profiles:" "$yml_file"; then
                # Update existing profiles section
                sed -i.bak 's/active: .*/active: dev/' "$yml_file"
            else
                # Add profiles section after application name
                sed -i.bak '/name: /a\
  profiles:\
    active: dev' "$yml_file"
            fi
            echo "✅ Enabled dev profile in $service_dir"
        else
            echo "ℹ️  Dev profile already enabled in $service_dir"
        fi
    elif [ "$action" = "disable" ]; then
        # Remove or comment out dev profile
        if grep -q "active: dev" "$yml_file"; then
            sed -i.bak 's/active: dev/active: local/' "$yml_file"
            echo "✅ Disabled dev profile in $service_dir"
        else
            echo "ℹ️  Dev profile already disabled in $service_dir"
        fi
    fi
}

check_status() {
    local service_dir=$1
    local yml_file="$service_dir/src/main/resources/application.yml"

    if [ ! -f "$yml_file" ]; then
        echo "❌ Not found"
        return 1
    fi

    if grep -q "active: dev" "$yml_file"; then
        echo -e "${RED}🔥 ENABLED${NC}"
    else
        echo -e "${GREEN}✅ Disabled${NC}"
    fi
}

# Services with database reset components
SERVICES=(
    "auth-service"
    "user-service"
    "message-service"
    "group-service"
)

case $1 in
    "enable")
        echo -e "${YELLOW}⚠️  WARNING: Enabling database reset will CLEAR ALL DATA on service startup!${NC}"
        echo "Are you sure you want to continue? (y/N)"
        read -r confirmation
        if [[ $confirmation =~ ^[Yy]$ ]]; then
            echo ""
            echo "🔥 Enabling database reset for all services..."
            for service in "${SERVICES[@]}"; do
                update_application_yml "$service" "enable"
            done
            echo ""
            echo -e "${RED}🚨 DATABASE RESET IS NOW ENABLED!${NC}"
            echo "📝 Services will clear their databases on next startup"
            echo "🔧 To start services with reset: ./start-dev.sh"
        else
            echo "❌ Operation cancelled"
        fi
        ;;
    "disable")
        echo "🛡️  Disabling database reset for all services..."
        for service in "${SERVICES[@]}"; do
            update_application_yml "$service" "disable"
        done
        echo ""
        echo -e "${GREEN}✅ Database reset disabled for all services${NC}"
        ;;
    "status")
        echo "📊 Database Reset Status:"
        echo "========================"
        for service in "${SERVICES[@]}"; do
            printf "%-20s " "$service:"
            check_status "$service"
        done
        echo ""
        echo "🗑️  TODO: Remember to delete database reset components later!"
        ;;
    *)
        show_usage
        exit 1
        ;;
esac
