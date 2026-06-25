JWT Claim Class Mediator

[This extention applies to WSO2 API Manager and WSO2 Integrator runtimes that use Synapse as the internal mediation engine. The following instructions describe how this is being typically used with WSO2 API Manager]

This project provides a custom WSO2 Class Mediator to extract JWT claims from the incoming Authorization header and expose them as Synapse message context properties.

------------------------------------------------------------

BUILD AND ARTIFACT

Build the project:

`mvn clean package`

Output JAR:

`target/jwt-claim-mediator-1.0.0.jar`

------------------------------------------------------------

ADD THE CLASS-MEDIATOR TO WSO2 API MANAGER

Copy JAR to libs folder:

`<APIM_HOME>/repository/components/lib/`

Example:

`cp target/jwt-claim-mediator-1.0.0.jar $APIM_HOME/repository/components/lib/`

------------------------------------------------------------

ENABLE OUTBOUND AUTH HEADER

Edit the :`$APIM_HOME/repository/conf/deplyment.toml` file and modify the following.

```toml
[apim.oauth_config]
enable_outbound_auth_header = true
```

------------------------------------------------------------

RESTART API MANAGER:

`sh api-manager.sh`

------------------------------------------------------------

CONFIGURE CLASS MEDIATOR IN API

Add this to your mediation sequence:
```xml
<class name="org.wso2.mi.JwtClaimMediator">
    <property name="claimName" value="iss"/>
    <property name="outputProperty" value="jwtIssuer"/>
</class>
```

------------------------------------------------------------

LOG MEDIATOR EXAMPLE
```xml
<log level="custom">
    <property name="JWT Issuer" expression="get-property('jwtIssuer')"/>
</log>
```
------------------------------------------------------------

EXPECTED OUTPUT

If JWT contains:

`"iss": "https://localhost:9443/oauth2/token"`

Logs:

`JWT Issuer = https://localhost:9443/oauth2/token`

------------------------------------------------------------

NOTES

- JAR must be placed in repository/components/lib
- Server restart is required after deployment