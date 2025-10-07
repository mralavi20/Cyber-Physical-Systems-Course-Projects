#include <Wire.h>
#include <Arduino.h>

#define PIN_LDR_LEFT   A0
#define PIN_LDR_RIGHT  A1
#define PIN_TEMP       A2

#define IRRIGATION 1
#define ROTATION 2

#define ROTATE_RIGHT 1
#define ROTATE_LEFT 2

#define FLOW_OFF 0
#define FLOW_5 5
#define FLOW_10 10
#define FLOW_15 15 


constexpr uint8_t EDGE_ADDR_1  = 0x10;
constexpr uint8_t EDGE_ADDR_2  = 0x11;


void setup() {
  Wire.begin();
  Serial.begin(9600);
  Serial.println(F("[CNTR] running..."));
}

void loop() {
  
  float tempC = readTemperature();
  int ldrL = analogRead(PIN_LDR_LEFT);
  int ldrR = analogRead(PIN_LDR_RIGHT);

  Serial.print(F("[TEMP] T=")); Serial.print(tempC);
  Serial.print(F(" [LLDR] L=")); Serial.print(ldrL);
  Serial.print(F(" [RLDR] R=")); Serial.println(ldrR);


  int moist1 = request_from_slave(EDGE_ADDR_1);

  Serial.print(F("[Moist1] M1=")); Serial.println(moist1);

  int rate1 = decideIrrigationRate(moist1, tempC);
  int angle1 = decideRotationAngle(ldrR, ldrL);

  sendIrrigation(EDGE_ADDR_1, rate1);
  // Serial.println("done");
  sendRotate(EDGE_ADDR_1, angle1);
  delay(500);
  int moist2 = request_from_slave(EDGE_ADDR_2);

  Serial.print(F("[Moist2] M2=")); Serial.println(moist2);

  int rate2 = decideIrrigationRate(moist2, tempC);
  delay(200);
  int angle2 = decideRotationAngle(ldrR, ldrL);
  delay(200);
  sendIrrigation(EDGE_ADDR_2, rate2);
  delay(200);
  sendRotate(EDGE_ADDR_2, angle2);
  
  delay(500);
  Serial.println("[END LOOP]");
}

int decideIrrigationRate(uint8_t moisture, float temperature) {
  if (moisture > 80) {
    return FLOW_OFF;
  } 
  else if (moisture < 50) {
    return FLOW_15;
  } 
  else {
    if (temperature > 25.0) {
      return FLOW_10;
    } else {
      return FLOW_5;
    }
  }
}

int decideRotationAngle(int ldrRight, int ldrLeft) {
  if (ldrLeft < ldrRight) {
    return ROTATE_RIGHT;
  } else {
    return ROTATE_LEFT;
  }
}


float readTemperature() {
  int val = analogRead(PIN_TEMP);
  float mv = val * (5000.0 / 1023.0);
  return mv / 10.0;                      
}

void sendIrrigation(uint8_t addr, int rate){
  char buffer[15];
  snprintf(buffer, sizeof(buffer), "0x%02x-1-%d",addr, rate);
  Wire.beginTransmission(addr);
  Wire.write(buffer);
  Wire.endTransmission();
  Serial.print(F("[HOST] 0x")); Serial.print(addr, HEX);
  Serial.print(F(" [IRRIG] ")); Serial.println(rate);
}

void sendRotate(uint8_t addr, int8_t delta){
  char buffer[15];
  snprintf(buffer, sizeof(buffer), "0x%02x-2-%d",addr, delta);
  Wire.beginTransmission(addr);
  Wire.write(buffer);
  Wire.endTransmission();
  Serial.print(F("[HOST] 0x")); Serial.print(addr, HEX);
  Serial.print(F(" [ROT] ")); Serial.println(delta);
}


uint8_t request_from_slave(uint8_t port){
  int numBytesToRequest=12;
  Wire.requestFrom(port, (uint8_t)numBytesToRequest); 
  int cnt = Wire.available();
    char buffer[numBytesToRequest];
    int idx = 0;
    for (int i = 0; i < numBytesToRequest;i++) {

      if (Wire.available()) {
        char c = Wire.read();
        if (int(c) != -1) {   
          buffer[idx] = c;
          idx ++;
        }
      }
    }
    buffer[idx] = '\0'; 
    Serial.println(buffer);

    uint8_t hostId;
    int moistureValue;

    int parsed = sscanf(buffer, "0x%2hhx-M-%d", &hostId, &moistureValue);

    if (parsed == 2) {
        Serial.print("[RCV] Host ID: 0x"); Serial.print(hostId, HEX);
        Serial.print(" [Moisture]  "); Serial.println(moistureValue);
    } else {
        Serial.println("[ERR] Invalid format!");
    }
  return moistureValue;
}

