// Lab17_Control.c
// Runs on MSP432
// Implementation of the control system.
// Daniel and Jonathan Valvano
// September 12, 2017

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

#include <stdint.h>
#include "msp.h"
#include "../inc/Clock.h"
#include "../inc/CortexM.h"
#include "../inc/PWM.h"
#include "../inc/LaunchPad.h"
#include "../inc/Motor.h"
#include "../inc/Bump.h"
#include "../inc/TimerA1.h"
#include "../inc/IRDistance.h"
#include "../inc/SysTickInts.h"
#include "../inc/Tachometer.h"
#include "../inc/Reflectance.h"
#include "../inc/FlashProgram.h"

#define FLASH_BANK1_MIN     0x00020000  // Flash Bank1 minimum address
#define FLASH_BANK1_MAX     0x0003FFFF  // Flash Bank1 maximum address


uint8_t Data;       // data returned from Reflectance_End
uint32_t mScnt;     // mS count used to time Reflectance_Start, Reflectance_End
uint32_t Delay;     // Used to count the total mS in the current state
uint8_t dataValid; // indicates that Data is valid, and should be used to update Input

/** Use these as initial values for your Left/Right Motor PWM */
uint16_t UL = 6000;
uint16_t UR = 6000;

void SysTick_Handler(void)
{ // every 1ms
    // write this as part of Lab 10
    if (mScnt == 0)
        Reflectance_Start();
    if (mScnt == 1)
    {
        Data = Reflectance_End();
        dataValid = 1;
    }
    mScnt++;
    if (mScnt == 5 )
        mScnt = 0;
    Delay++;
}

// Reset all bytes of the FLASH ROM storage area to 0xFF
void Debug_FlashInit(void)
{
    // write this as part of Lab 10
    uint32_t eraseAddr = 0x20000;
    while (eraseAddr < 0x40000)
    {
        Flash_Erase(eraseAddr);
        eraseAddr += 4096;
    }
}

// record 32 halfwords
uint32_t addr = 0;
void Debug_FlashRecord(uint16_t *pt){
  if (!addr) addr = FLASH_BANK1_MIN;
  Flash_FastWrite((uint32_t *)pt, addr, 16); // 16 words is 32 halfwords, 64 bytes
  addr=addr+64;
}

//******************************************************
// Distance to wall proportional control
// Incremental speed control
// Integral control, Line follower
void Controller(void){
// write this as part of Lab 17
    // check if at end of track, stop the motors, turn off interrupts..
    int Kp = 1400;   // Proportionality constant - you should tune this

    if (Data == 0xFF) {
        Motor_Stop();
        DisableInterrupts();
        return;
    }

    int position = Reflectance_Position(Data);
    int UPL = (Kp*position)>>6; // >> 6 ==> divide by 64
    uint16_t newUL = UL + UPL;
    uint16_t newUR = UR - UPL;
    if (newUL < 2)
        newUL = 2;
    else if (newUL > 14998)
        newUL = 14998;
    if (newUR < 2)
       newUR = 2;
    else if (newUR > 14998)
       newUR = 14998;
    Motor_Forward(newUL,newUR);
}

void main(void){
  DisableInterrupts();
// initialization
  Delay = 0;
  mScnt = 0;
  Clock_Init48MHz();
  LaunchPad_Init();
  Reflectance_Init();
  Motor_Init();
  SysTickInts_Init(48000, 3);
  Debug_FlashInit();
  EnableInterrupts();

  while (LaunchPad_Input() == 0)
      ;  // wait for touch
  while (LaunchPad_Input())
      ;     // wait for release

  Motor_Forward(UL,UR);
  while(1){
      if (dataValid) {
          Controller();
          dataValid = 0;
      }
  }
}

