// Lab16_Tachmain.c
// Runs on MSP432
// Test the operation of the tachometer by implementing
// a simple DC motor speed controller.
// Daniel Valvano
// September 5, 2017

/* This example accompanies the books
   "Embedded Systems: Introduction to the MSP432 Microcontroller",
       ISBN: 978-1512185676, Jonathan Valvano, copyright (c) 2017
   "Embedded Systems: Real-Time Interfacing to the MSP432 Microcontroller",
       ISBN: 978-1514676585, Jonathan Valvano, copyright (c) 2017
   "Embedded Systems: Real-Time Operating Systems for ARM Cortex-M Microcontrollers",
       ISBN: 978-1466468863, , Jonathan Valvano, copyright (c) 2017
 For more information about my classes, my research, and my books, see
 http://users.ece.utexas.edu/~valvano/

Simplified BSD License (FreeBSD License)
Copyright (c) 2017, Jonathan Valvano, All rights reserved.

Redistribution and use in source and binary forms, with or without modification,
are permitted provided that the following conditions are met:

1. Redistributions of source code must retain the above copyright notice,
   this list of conditions and the following disclaimer.
2. Redistributions in binary form must reproduce the above copyright notice,
   this list of conditions and the following disclaimer in the documentation
   and/or other materials provided with the distribution.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE
LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED
AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE
USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

The views and conclusions contained in the software and documentation are
those of the authors and should not be interpreted as representing official
policies, either expressed or implied, of the FreeBSD Project.
*/

// Pololu #3542 Romi Encoder connected to Pololu #3543 Motor Driver and Power Distribution Board
//   This connects motor, power, encoders, and grounds.  Kit includes this hardware.  See images.
// Sever VPU = VREG jumper on Motor Driver and Power Distribution Board and connect VPU to 3.3V.
//   This is necessary because MSP432 inputs are not 5V tolerant.
// Left Encoder A connected to P8.2 (J5)
// Left Encoder B connected to P9.2 (J5)
// Right Encoder A connected to P10.4 (J5)
// Right Encoder B connected to P10.5 (J5)

// Sever VCCMD=VREG jumper on Motor Driver and Power Distribution Board and connect VCCMD to 3.3V.
//   This makes P3.7 and P3.6 low power disables for motor drivers.  0 to sleep/stop.
// Sever nSLPL=nSLPR jumper.
//   This separates P3.7 and P3.6 allowing for independent control
// Left motor direction connected to P1.7 (J2.14)
// Left motor PWM connected to P2.7/TA0CCP4 (J4.40)
// Left motor enable connected to P3.7 (J4.31)
// Right motor direction connected to P1.6 (J2.15)
// Right motor PWM connected to P2.6/TA0CCP3 (J4.39)
// Right motor enable connected to P3.6 (J2.11)

// See Bump.c for bumper connections (Port 8 or Port 4)

#include <stdint.h>
#include "msp.h"
#include "../inc/Clock.h"
#include "../inc/CortexM.h"
#include "../inc/LaunchPad.h"
#include "../inc/Motor.h"
#include "../inc/Nokia5110.h"
#include "../inc/Tachometer.h"
#include "../inc/TimerA1.h"
#include "../inc/TA3InputCapture.h"
#include "../inc/FlashProgram.h"
#include "../inc/Bump.h"

#define P2_4 (*((volatile uint8_t *)(0x42098070)))
#define P2_3 (*((volatile uint8_t *)(0x4209806C)))
#define P2_2 (*((volatile uint8_t *)(0x42098068)))
#define P2_1 (*((volatile uint8_t *)(0x42098064)))
#define P2_0 (*((volatile uint8_t *)(0x42098060)))
#define P5I_0 (*((volatile uint8_t *)(0x42098800)))   // Right B
#define P5I_2 (*((volatile uint8_t *)(0x42098808)))   // Left B
#define SIZE 1024

int16_t  TachBufferRt[2*SIZE];
int16_t  TachBufferLt[2*SIZE];
uint16_t SpeedBufferRt[SIZE];      // RPM
uint16_t SpeedBufferLt[SIZE];      // RPM
uint16_t PeriodBufferRt[2*SIZE];     // 1/12MHz = 0.083 usec
uint16_t PeriodBufferLt[2*SIZE];     // 1/12MHz = 0.083 usec
uint32_t Duty,DutyBuffer[SIZE];  // 0 to 15000
uint32_t Time; // in 0.01 sec
uint16_t PeriodRt;              // (1/SMCLK) units = 83.3 ns units
uint16_t FirstRt;            // Timer A3 first edge, P10.4
uint16_t LastRt;
uint16_t tachRt=0;
uint16_t tachLt=0;
int DoneRt;     // set each rising
uint16_t PeriodLt;              // (1/SMCLK) units = 83.3 ns units
uint16_t FirstLt;               // Timer A3 first edge, P10.5
uint16_t LastLt;               // Timer A3 first edge, P10.5
int DoneLt;                     // set each rising
int trackRight = 0;
int trackLeft = 0;
int index = 0;
int lcnt = 0;
int rcnt = 0;

// max period is (2^16-1)*83.3 ns = 5.4612 ms
// min period determined by time to run ISR, which is about 1 us
void PeriodMeasure0(uint16_t time){
//  P2_0 = P2_0^0x01;           // thread profile, P2.0
//  PeriodRt = (time - First0)&0xFFFF; // 16 bits, 83.3 ns resolution
    if (rcnt == 0) FirstRt = time;
    if (rcnt > 0) LastRt = time;
    //DoneRt = 1;
    rcnt++;
    tachRt = (P5I_0)?tachRt+1:tachRt-1;
//  if (trackRight) {
//      if ((index >=0) && (index < SIZE)) {
//          PeriodBuffer[index] = Period0;
//
//      } else if (index == SIZE) {
//          Motor_Stop();
//          WaitForInterrupt();
//      }
//      index++;
//  }
}
// max period is (2^16-1)*83.3 ns = 5.4612 ms
// min period determined by time to run ISR, which is about 1 us
void PeriodMeasure2(uint16_t time){
//  P2_4 = P2_4^0x01;           // thread profile, P2.4
    if (lcnt == 0) FirstLt = time;
    if (lcnt > 0) LastLt = time;
    lcnt++;
//    DoneLt = 1;
    tachLt = (P5I_2)?tachLt+1:tachLt-1;
//    Period2 = (time - First2)&0xFFFF; // 16 bits, 83.3 ns resolution
//  First2 = time;                   // setup for next
//  Done2 = 1;
//  if (trackLeft) {
//      if ((index >=0) && (index < SIZE)) {
//          PeriodBuffer[index] = Period2;
//
//      } else if (index == SIZE) {
//          Motor_Stop();
//          WaitForInterrupt();
//      }
//      index++;
//  }
}

void Collect(void){
//  P2_1 = P2_1^0x01;    // thread profile, P2.1
  if(rcnt <2) PeriodRt = 65535; // stopped
  else PeriodRt = ((LastRt-FirstRt)&0xFFFF)/(rcnt-1);
  if(lcnt <2) PeriodLt = 65535; // stopped
  else PeriodLt = ((LastLt-FirstLt)&0xFFFF)/(lcnt-1);
  DoneRt = DoneLt = 0;   // set on subsequent
  rcnt = lcnt = 0;
  if(Time==100){       // 1 sec
    Duty = 7500;
    Motor_Forward(Duty,Duty);    // 50%
  }
  if(Time==200){       // 2 sec
    Duty = 11250;
    Motor_Forward(Duty,Duty);  // 75%
  }
  if(Time==300){       // 3 sec
    Duty = 7500;
    Motor_Forward(Duty,Duty);    // 50%
  }
  if(Time==400){       // 4 sec
    Duty = 3750;
    Motor_Forward(Duty,Duty);    // 25%
  }
  if(Time<500){       // 5 sec
    SpeedBufferRt[Time] = 1000000/PeriodRt;
    PeriodBufferRt[Time] = PeriodRt;
    SpeedBufferLt[Time] = 1000000/PeriodLt;
    PeriodBufferLt[Time] = PeriodLt;
    //DutyBuffer[Time] = Duty;
    Time = Time+1;
  }
  if((Time==500)||Bump_Read()){
    Duty = 0;
    Motor_Stop();     // 0%
    TimerA1_Stop();
  }
}

#define FLASH_BANK1_MIN     0x00020000  // Flash Bank1 minimum address
#define FLASH_BANK1_MAX     0x0003FFFF  // Flash Bank1 maximum address
void Debug_FlashInit(void){ uint32_t addr;
  Flash_Init(48);
  for(addr=FLASH_BANK1_MIN;addr<0x0003FFFF;addr=addr+4096){
    if(Flash_Erase(addr)==ERROR){
      while(1){
        LaunchPad_Output(BLUE);  Clock_Delay1ms(200);
        LaunchPad_Output(RED);  Clock_Delay1ms(500);
        LaunchPad_Output(GREEN);  Clock_Delay1ms(300);
      }
    }
  }
}
// record 32 halfwords
uint32_t addr = 0;
void Debug_FlashRecord(uint16_t *pt){
  if (!addr) addr = FLASH_BANK1_MIN;
  Flash_FastWrite((uint32_t *)pt, addr, 16); // 16 words is 32 halfwords, 64 bytes
  addr=addr+64;
}

uint16_t lTach, rTach;
enum TachDirection lDir, rDir;
int32_t lStep,plStep;
int32_t rStep, prStep;

void TachCollect() {
    int index = Time;
//    Tachometer_Get(&lTach,&lDir,&lStep,&rTach,&rDir,&rStep);
    lStep = TachometerGetLeft();
    rStep = TachometerGetRight();
//    if (lStep == plStep) lDir = STOPPED;
//    if (rStep == prStep) rDir = STOPPED;
    plStep = lStep;
    prStep = rStep;
    if (Time == 150) {
        Motor_Backward(Duty,Duty);
    }
    if (Time == 300) {
        Duty = 7500;
        Motor_Forward(Duty,Duty);
    }
    if (Time == 450) {
        Motor_Backward(Duty,Duty);

    }
    if (Time == 600) {
        Duty = 11250;
        Motor_Forward(Duty,Duty);
    }
    if (Time == 750) {
        Motor_Backward(Duty,Duty);

    }
    if (Time == 900) {
        Duty = 2000;
        Motor_Forward(Duty,Duty);
    }
    if (Time == 1000) {
        Duty = 0;
        Motor_Stop();
    }
    if (Time == 1024) {
        TimerA1_Stop();
    } else {
        TachBufferRt[index]=rStep;
        TachBufferLt[index]=lStep;
//      not collecting Direction information here..
//        index++;
//        TachBufferRt[index]=(int32_t) rDir;
//        TachBufferLt[index]=(int32_t) lDir;
        Time++;
    }
}

#define DUTY_STEP 750;
int mIndex = 0;
int collectRight = 0;

void MotorCollect() {
    if (Time == 0) {
        NVIC->ISER[0] = (NVIC->ISER[0] & ~0x0000C000)| 0x00008000;
    }
    if (((Time & 0x00000030) == 0x00000020) || ((Time & 0x00000030)==0x00000010)) { // record 32 samples consecutive samples
        if (collectRight) {
            TachBufferRt[mIndex]=tachRt;
            if(rcnt <2) PeriodRt = 65535; // stopped
            else PeriodRt = ((LastRt-FirstRt)&0xFFFF)/(rcnt-1);
            PeriodBufferRt[mIndex] = PeriodRt;
        } else {
            TachBufferLt[mIndex]=tachLt;
            if(lcnt <2) PeriodLt = 65535; // stopped
            else PeriodLt = ((LastLt-FirstLt)&0xFFFF)/(lcnt-1);
            PeriodBufferLt[mIndex] = PeriodLt;
        }
        mIndex++;
    }
    if ((Duty == 14998) && ((Time & 0x00000030)== 0x00000030)) {
        if (collectRight) {
            Motor_Stop();
            TimerA1_Stop();
        }
    }
    Time ++;
    if (!(Time & 0x0000003F)) {
        Duty += DUTY_STEP;
        if (Duty > 15000) {
            collectRight = 1;
            mIndex = 0;
            Duty = 0;
            NVIC->ISER[0] = (NVIC->ISER[0] & ~0x0000C000)| 0x00004000;
        }
        tachLt = 0;
        tachRt = 0;
        if (Duty == 15000) Duty = 14998;  // max duty cycle is 14998/15000
        Motor_Forward(Duty,Duty);
    }
    rcnt = 0;
    lcnt = 0;

}

void MotorTachCollect() {
    if (((Time & 0x00000030) == 0x00000020) || ((Time & 0x00000030)==0x00000010)) { // record 32 samples consecutive samples
        PeriodBufferRt[mIndex] = TachometerGetRight();
        PeriodBufferLt[mIndex] = TachometerGetLeft();
        mIndex++;
    }
    if ((Duty == 14998) && ((Time & 0x00000030)== 0x00000030)) {
        Motor_Stop();
        TimerA1_Stop();
    }
    Time ++;
    if (!(Time & 0x0000003F)) {
        Duty += DUTY_STEP;
        TachometerClear();
        if (Duty == 15000) Duty = 14998;  // max duty cycle is 14998/15000
        Motor_Forward(Duty,Duty);
    }

}

void main(void){
    int i;
    DisableInterrupts();
    Clock_Init48MHz();   // 48 MHz clock; 12 MHz Timer A clock
    LaunchPad_Init();
    while(!LaunchPad_Input()){}; // wait for release
    LaunchPad_Output(RED);
    Debug_FlashInit(); // erase flash if either switch pressed
    while(LaunchPad_Input()){}; // wait for release
    Time = 0; Duty = 3750;
    Bump_Init();
    Motor_Init();   // activate Lab 13 software
    lStep = 0;
    plStep = 0;
    rStep = 0;
    prStep = 0;
    Tachometer_Init();
    TimerA1_Init(&TachCollect,5000); // 100 Hz
    Motor_Forward(Duty,Duty); // 25%
    EnableInterrupts();
    while(1){
        WaitForInterrupt();
        if(Time==1024){
            addr = 0;
            LaunchPad_Output(GREEN);
            for(i=0;i<256;i++){
                Debug_FlashRecord((uint16_t *) &TachBufferLt[32*i]);
            }
            for(i=0;i<256;i++){
                Debug_FlashRecord((uint16_t *) &TachBufferRt[32*i]);
            }
            while(1){
                LaunchPad_Output(BLUE);
                Clock_Delay1ms(200);
            }
        }
    }
}
