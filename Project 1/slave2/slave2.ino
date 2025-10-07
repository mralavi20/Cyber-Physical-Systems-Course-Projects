#include <Wire.h>
#include <Servo.h>

#define SLAVE_ADDR    0x11

#define IRRIGATION 1
#define ROTATION 2

#define ROTATE_RIGHT 1
#define ROTATE_LEFT 2

#define FLOW_OFF 0
#define FLOW_5 5
#define FLOW_10 10
#define FLOW_15 15 

const uint8_t PIN_SOIL = A2;   
volatile uint8_t lastMoisture = 0;

Servo myServo;


void setup() {
  Serial.begin(9600);
  Serial.println(F("[SLV1] Booting..."));
  myServo.attach(9);
  pinMode(3, OUTPUT); // Motor connected to pin 3
  pinMode(10, OUTPUT); // LED
  pinMode(11, OUTPUT); // LED
  pinMode(12, OUTPUT); // LED
  pinMode(A4, INPUT_PULLUP);   
  pinMode(A5, INPUT_PULLUP);   
  
  Wire.begin((uint8_t)SLAVE_ADDR);

  Wire.onRequest(requestEvent);
  Wire.onReceive(recieveEvent);

  Serial.print(F("[SLV1] Ready @0x"));
  Serial.println(SLAVE_ADDR, HEX);
}

void loop() {  
  static uint32_t t0 = millis();
  if (millis() - t0 >= 20) {
    t0 = millis();
    int raw = analogRead(PIN_SOIL);                 
    lastMoisture = map(raw, 1023, 0, 0, 100);       
    Serial.print(F("[MOIST] ADC=")); Serial.print(raw);
    Serial.print(F("  %= ")); Serial.print(lastMoisture); Serial.println(F("%"));
  }
  
  delay(100);
}

void requestEvent() {
  char buffer[10];


  if(lastMoisture==0){
    snprintf(buffer, sizeof(buffer), "0x%02x-M-00\n",SLAVE_ADDR);  
  }else if(lastMoisture < 10) {
    snprintf(buffer, sizeof(buffer), "0x%02x-M-0%d\n",SLAVE_ADDR,lastMoisture);  
  } else{
    snprintf(buffer, sizeof(buffer), "0x%02x-M-%d\n",SLAVE_ADDR, lastMoisture);
  } 
  Wire.write(buffer);
  Serial.print("Sent: ");
  Serial.println(buffer);
}

void recieveEvent(int bytesReceived) {
  char buffer[32]; 
  int idx = 0;

  while (Wire.available() && idx < sizeof(buffer) - 1) {
    char c = Wire.read();
    buffer[idx++] = c;
  }
  buffer[idx] = '\0'; 

  Serial.print("Received: ");
  Serial.println(buffer);

  uint8_t hostId;
  int command;
  int value;

  int parsed = sscanf(buffer, "0x%02x-%d-%d", &hostId, &command, &value);

  if (hostId == SLAVE_ADDR) {
    if (command == IRRIGATION) {
      doIrrigation(value);
    }
    else if(command == ROTATION) {
      doRotation(value);
    }
  }
}


void doIrrigation(uint8_t rate) {
  Serial.print("Doing irrigation with rate:"); Serial.println(rate);
  // Map rate (0-15) to PWM (0-255)
  int pwmValue = map(rate, 0, 15, 0, 255);
  analogWrite(3, pwmValue); // Set motor speed

  Serial.print("Set motor PWM to: ");
  Serial.println(pwmValue);
  switch(rate){
    case FLOW_5: digitalWrite(10,HIGH); digitalWrite(11,LOW); digitalWrite(12,LOW); break;
    case FLOW_10: digitalWrite(11,HIGH); digitalWrite(10,LOW); digitalWrite(12,LOW);break;
    case FLOW_15: digitalWrite(12,HIGH); digitalWrite(10,LOW); digitalWrite(11,LOW);break;
    default:  digitalWrite(10,LOW); digitalWrite(11,LOW); digitalWrite(12,LOW);
  }
}

void doRotation(uint8_t angle) {
    Serial.print("Doing rotation with angle:"); Serial.println(angle);
    if(angle==ROTATE_RIGHT){
      myServo.write(180);
    }
    else if(angle==ROTATE_LEFT){
      myServo.write(0);
    }
}
