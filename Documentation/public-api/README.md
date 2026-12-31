# How to generate javadoc and integrate it to Portal documentation

1. Execute: `mvn clean process-resources`. Javadoc is created in folder `target`
2. How to integrate javadoc to Portal documentation
    * Start docker to generate Portal documenatation
    * Copy all stuff in `Documentation\public-api\target` to `Documentation\portal-guide\build\html\portal-developer-guide\public-api`