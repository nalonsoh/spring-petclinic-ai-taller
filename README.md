# spring-petclinic-ai
Este repo es una copia de los siguientes repositorios a fecha de *28/02/2025*:
 - https://github.com/spring-petclinic/spring-petclinic-angular
 - https://github.com/spring-petclinic/spring-petclinic-rest
 
Con las siguientes modificaciones:
 - Componente de chat añadido
 - pom.xml del backend modificado (se añade el Bill of materials de Spring AI y los repos Maven de Spring, ya que la versión que usamos aún no esta subida al repositorio central de maven)
 - Configuración de CORS para Spring Boot

### Uso del frontal
Para usar el **componente de chat**, descomentar la siguiente línea:
```
<app-chat></app-chat>
```
en el archivo *spring-petclinic-ai\spring-petclinic-angular\src\app\app.component.html*

Para instalar las dependencias del proyecto usar:
```
npm install
```
Para arrancar el frontal usar:
```
npm start
```