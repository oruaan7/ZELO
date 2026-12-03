FROM postgres:17-alpine
RUN apk add --no-cache tzdata
ENV TZ=America/Sao_Paulo
COPY backup.sh /usr/local/bin/backup.sh
RUN chmod +x /usr/local/bin/backup.sh
COPY crontab /etc/crontabs/root
CMD ["crond", "-f", "-l", "2"]
