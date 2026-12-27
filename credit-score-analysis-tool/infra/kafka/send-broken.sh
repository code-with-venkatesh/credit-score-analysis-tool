#!/bin/sh
# Sends a message that is not JSON, and then shows the dead letter topic.
KAFKA="/opt/kafka/bin"
TOPIC="financial-data-updated"

echo "hello" | $KAFKA/kafka-console-producer.sh --bootstrap-server kafka:19092 --topic $TOPIC
echo "Sent: hello"
echo "Messages in $TOPIC-dlt:"
$KAFKA/kafka-console-consumer.sh --bootstrap-server kafka:19092 --topic $TOPIC-dlt --from-beginning --timeout-ms 6000 2>/dev/null
exit 0
