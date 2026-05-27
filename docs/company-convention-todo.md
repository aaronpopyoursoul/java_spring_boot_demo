# Company Convention TODO

目前專案先使用示範 root package：

1. `com.example.financial.insurance`

若要切換成你公司實際規範，建議替換以下項目：

1. Java root package
2. Maven groupId / artifactId
3. API code prefix
4. 共用例外與回傳框架接點

目前已先集中可替換的企業風格常數：

1. [src/main/java/com/example/financial/insurance/common/code/ApiCode.java](src/main/java/com/example/financial/insurance/common/code/ApiCode.java)

若你提供正式 package 命名，我下一輪可以直接幫你做語意安全的全專案 rename。