FROM alpine:latest

# Install ClamAV and required tools
RUN apk update && apk add --no-cache \
    clamav \
    clamav-daemon \
    clamav-libunrar \
    bash \
    curl

# Create ClamAV directories
RUN mkdir -p /run/clamav /var/lib/clamav /var/log/clamav && \
    chown -R clamav:clamav /run/clamav /var/lib/clamav /var/log/clamav

# Copy default config and enable TCP socket
RUN sed -i 's/#TCPSocket 3310/TCPSocket 3310/' /etc/clamav/clamd.conf && \
    sed -i 's/#TCPAddr 127.0.0.1/TCPAddr 0.0.0.0/' /etc/clamav/clamd.conf && \
    sed -i 's/#Foreground yes/Foreground yes/' /etc/clamav/clamd.conf && \
    sed -i 's/User clamscan/User clamav/' /etc/clamav/clamd.conf

# First-time virus DB download
RUN freshclam

# Expose ClamAV daemon port
EXPOSE 3310

# Automatically update DB and start daemon
CMD freshclam -d & clamd -F
