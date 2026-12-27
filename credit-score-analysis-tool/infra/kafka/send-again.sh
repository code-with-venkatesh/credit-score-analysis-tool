#!/bin/sh
# Takes the first credit check message and sends it one more time.
KAFKA="/opt/kafka/bin"
SERVER="--bootstrap-server kafka:19092 --topic financial-data-updated"

MESSAGE=$($KAFKA/kafka-console-consumer.sh $SERVER --from-beginning --max-messages 1 2>/dev/null)
echo "$MESSAGE" | $KAFKA/kafka-console-producer.sh $SERVER
echo "Sent again: $MESSAGE" | cut -c1-90
