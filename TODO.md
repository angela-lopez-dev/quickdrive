## TODO
* [x] Enable user configuration via unique configuration file
* Setup database
    * [X] default sqlite database
    * [ ] flyway setup
      * [x] find a way to destroy local sqlite database after test
      * [ ] postgresql init db scripts
      * tests 
        * [ ] mockito -> https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
    * [ ] external database
      * [ ] set custom property source to a lower precedence to allow overriding
      * [ ] vendors
          * [x] postgres
          * [ ] oracle
          * [ ] mariaDb
          * [ ] mysql
          * [ ] sql server
          * [ ] sqlite (external)
        * [ ] depending on configuration, will create database schema if missing
    * [ ] Update documentation
* Setup backend
* Setup relationship between file system and database
* Compression
* File upload / download mechanism
* Antivirus scan
* Authentication
* File-level authorities
* DockerFile
* Documentation & configuration