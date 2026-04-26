compileServer:
	javac -cp .:junit5.jar *.java

startServer: compileServer
	java WebApp

runAllTests:
	javac -cp .:junit5.jar *.java
	java -jar junit5.jar -cp . --select-class BackendTests --select-class FrontendTests

clean:
	rm -f *.class

