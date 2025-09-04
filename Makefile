startServer: 
	javac -cp .:../junit5.jar DijkstraGraph.java
	javac WebApp.java
	java WebApp 8000
runAllTests:
	javac -cp .:../junit5.jar BackendTests.java
	java -jar ../junit5.jar -cp . -c BackendTests

clean:
	rm -f *.class
