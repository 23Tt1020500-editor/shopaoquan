FROM tomcat:10.1-jdk21
RUN rm -rf /usr/local/tomcat/webapps/*
COPY dist/shopaoquan.war /usr/local/tomcat/webapps/ROOT.war
COPY start.sh /usr/local/tomcat/start.sh
RUN chmod +x /usr/local/tomcat/start.sh
CMD ["/usr/local/tomcat/start.sh"]
