package com.project.sync_service.sync_service.util;

public class GlobalConstants {

  static final public String SERVICE_NAME="sync-service";

  public enum ENTITY {
    USER,
    ACCOUNTS,
    CUSTOM
};

  public enum ENTITY_ACTION {
    CREATE,
    UPDATE,
    DELETE
  };


}
