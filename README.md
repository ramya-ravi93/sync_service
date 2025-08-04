**SETUP**

run following to setup Postgres
	
 ```sh setup.sh```

To setup kafka in local instance

Zookeeper

<pre>brew install zookeeper
zkserver start </pre>

Kafka:
<pre>brew install kafka
brew services start kafka</pre>

**Schema Migration**
- Flywaymigration is enabled for setting schema which should be created on application startup. Make sure to spring.flyway.enabled=true in application.properties

- Run the data seeding script in src/main/resources/db/data.sql to setup application and connectors for existing service integration.

**Application startup**
    
<pre> ./gradlew bootRun </pre>

**Data Flow:**

User create -> create CDC event -> ETL processor to transform destination payload -> publish to topic -> CrmReverseSyncConsumer service -> Update to external system

To create user entity use the following curl

	curl --location 'http://localhost:8000/v1/entities' \
	--header 'Content-Type: application/json' \
	--data-raw '{
	    "account_id": 1,
	    "email": "test@test.com",
	    "status": 1,
	    "first_name": "test test",
	    "custom_fields":{
	        "test": "test"
	    }
	}'


**Notes:**

- Have implemented the flow for user create flow, the same will be extended for update and create
- Applications setup for sync in seeding script sync-service -> crm-service
- Entity setup for in seeding script sync-service_user -> crm-service_user (connectors)
- Data would be synced to Mock CRM External service. Logged the transformed payload
- JSON mapper used in this transformation for the CREATE ACTION is
      {
        "operation": "shift",
        "spec": {
          "email": "email",
          "first_name": "name",
          "mobile_number": "phone_number",
          "id": "fields.cf_internal_service_id",
          "version": "fields.cf_internal_service_version"
        }
      }
- sync_status table will have the details of the sync.
- Conflict resolution for internal to external is handled in CrmReverseSyncConsumer service based on the timestamps 
- ETL pipeline for transforming data based JSON mapping configured is implement 
