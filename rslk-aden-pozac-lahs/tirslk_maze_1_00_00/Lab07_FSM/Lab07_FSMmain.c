// Lab07_FSMmain.c
// Runs on MSP432
// Student version of FSM lab, FSM with 2 inputs and 2 outputs.
// Rather than real sensors and motors, it uses LaunchPad I/O
// Daniel and Jonathan Valvano
// March 17, 2017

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
#include <stdio.h>
#include "msp.h"
#include "../inc/clock.h"
#include "../inc/LaunchPad.h"
#include "../inc/Reflectance.h"
#include "../inc/SysTickInts.h"
#include "../inc/CortexM.h"
#include "../inc/Motor.h"

/**
 * Part 1: Add the following code AFTER the last #include in Lab07_FSMmain.c
 */
#include "../inc/FlashProgram.h"

uint8_t testData[88] = { 3, 3, 3, 1, 1, 1, 1, 1, 1, 1, 3, 3, 3, 3, 3, 3, 2, 2,
                         2, 2, 2, 2, 3, 3, 3, 3, 3, 1, 1, 1, 0, 1, 3, 3, 3, 2,
                         2, 2, 0, 2, 3, 3, 3, 3, 3, 1, 1, 0, 0, 0, 0, 1, 3, 3,
                         2, 2, 2, 0, 0, 0, 0, 2, 2, 3, 3, 3, 3, 1, 1, 1, 2, 2,
                         2, 0, 0, 0, 3, 3, 3, 3, 3, 3, 3, 0, 0, 0, 0, 0 };



// Linked data structure
struct State
{
    uint32_t leftMotor;          // left motor on/off control
    uint32_t rightMotor;         // right motor on/off control
    uint32_t delay;              // time to delay in 1ms
    uint8_t LED1;                // value to display on LED1
    uint8_t LED2;                // value to display on LED2
    const struct State *next[4]; // Next if 2-bit input is 0-3
};
typedef const struct State State_t;

// Create User-Friendly ways to reference the FSM states
#define Center       &fsm[0]
#define LeftOff1     &fsm[1]   // Left Sensor - bit 4 is off
#define LeftOff2     &fsm[2]   // Left Sensor - bit 4 is off
#define RightOff1    &fsm[3]   // Right Sensor - bit 3 is off
#define RightOff2    &fsm[4]   // Right Sensor - bit 3 is off
#define LostLeft     &fsm[5]   // Both Sensors Off, previous state is RightOff*
#define LostRight    &fsm[6]   // Both Sensors Off, previous state is LeftOff*
#define Fwd15        &fsm[7]
#define Stop         &fsm[8]
#define Full_Stop    &fsm[9]

#define Red 0x01
#define Blue 0x02
#define Green 0x04

// State       Motor(L,R)   Delay   LED1,LED2   Next_0     Next_1     Next_2     Next_3
// Center      Both(1,1)    500     0,0         RightOff1  LeftOff1   RightOff1  Center
// LeftOff1    Left(1,0)    500     0,0         LostLeft   LeftOff2   RightOff1  Center
// LeftOff2    Both(1,1)    500     0,0         LostLeft   LeftOff1   RightOff1  Center
// RightOff1   Right(0,1)   500     0,0         LostRight  LeftOff1   RightOff2  Center
// RightOff2   Both(1,1)    500     0,0         LostRight  LeftOff1   RightOff1  Center
// LostLeft    Left(1,0)    1500    0,0         Fwd15      Fwd15      Fwd15      Fwd15
// LostRight   Right(0,1)   1500    0,0         Fwd15      Fwd15      Fwd15      Fwd15
// Fwd15       Both(1,1)    1500    0,0         Stop       LeftOff1   RightOff1  Center
// Stop        None(0,0)    500     0,0         Stop       LeftOff1   RightOff1  Center
//State_t fsm[10] = {
//        { 1, 1, 500, 0, 0x02, { RightOff1, LeftOff1, RightOff1, Center } }, // Center
//        { 1, 0, 500, 0, 0x04, { LostLeft, LeftOff2, RightOff1, Center } }, // LeftOff1
//        { 1, 1, 500, 0x01, 0x04, { LostLeft, LeftOff1, RightOff1, Center } }, // LeftOff2
//        { 0, 1, 500, 0, 0x01, { LostRight, LeftOff1, RightOff2, Center } }, // RightOff1
//        { 1, 1, 500, 0x01, 0x01, { LostRight, LeftOff1, RightOff1, Center } }, // RightOff2
//        { 1, 0, 1500, 0, 0x06, { Fwd15, Fwd15, Fwd15, Fwd15 } },  // LostLeft
//        { 0, 1, 1500, 0, 0x03, { Fwd15, Fwd15, Fwd15, Fwd15 } },  // LostRight
//        { 1, 1, 1500, 0, 0x07, { Stop, LeftOff1, RightOff1, Center } },  // Fwd5
//        { 0, 0, 500, 0x01, 0, { Stop, LeftOff1, RightOff1, Center } },  // Stop
//        { 0, 0, 100, 1, 0x07, { Full_Stop, Full_Stop, Full_Stop, Full_Stop } } // Full Stop
//        };
State_t fsm[10] = {
        { 4850, 5000, 5, 0, 0x02, { RightOff1, LeftOff1, RightOff1, Center } }, // Center
        { 4850, 0, 5, 0, 0x04, { LostLeft, LeftOff2, RightOff1, Center } }, // LeftOff1
        { 4850, 5000, 5, 0x01, 0x04, { LostLeft, LeftOff1, RightOff1, Center } }, // LeftOff2
        { 0, 5000, 5, 0, 0x01, { LostRight, LeftOff1, RightOff2, Center } }, // RightOff1
        { 4850, 5000, 5, 0x01, 0x01, { LostRight, LeftOff1, RightOff1, Center } }, // RightOff2
        { 4850, 0, 5, 0, 0x06, { Fwd15, Fwd15, Fwd15, Fwd15 } },  // LostLeft
        { 0, 5000, 5, 0, 0x03, { Fwd15, Fwd15, Fwd15, Fwd15 } },  // LostRight
        { 4850, 5000, 5, 0, 0x07, { Stop, LeftOff1, RightOff1, Center } },  // Fwd5
        { 0, 0, 5, 0x01, 0, { Stop, LeftOff1, RightOff1, Center } },  // Stop
        { 0, 0, 5, 1, 0x07, { Full_Stop, Full_Stop, Full_Stop, Full_Stop } } // Full Stop
        };

// Global Variables
State_t *Spt;       // pointer to the current state
uint32_t Input;     // the values of bits 4,3 of Data from Reflectance_End
uint32_t LeftOut;   // On/Off state of the Left motor (will change later)
uint32_t RightOut;  // On/Off state of the Right motor (will change later)

uint8_t Data;       // data returned from Reflectance_End
uint32_t msCnt;     // mS count used to time Reflectance_Start, Reflectance_End
uint32_t Delay;     // Used to count the total mS in the current state
uint8_t DataValid; // indicates that Data is valid, and should be used to update Input

void SysTick_Handler(void)
{ // every 1ms
    // start by copying your interrupt handler code from Lab06_GPIOmain.c
    // then add tracking of the current Delay in this state
    if (msCnt == 0)
    {
        Reflectance_Start();
    }

    if (msCnt == 1)
    {
        Data = Reflectance_End();
        DataValid = 1;
    }

    msCnt++;
    if (msCnt == 10)
    {
        msCnt = 0;
    }
    Delay++;
}


/**
 *  Part 2: Add the following code ABOVE the main method in Lab07_FSMmain.c
 *          When ready to run, rename your current main to main_fsm, and
 *          rename main_debug to main
 */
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

/* Runs the FSM based upon testData and records selected information in the FLASH ROM.
 */
int main_debug(void)
{
    Delay = 0;
    msCnt = 0;
    int count = 0;
    uint32_t romAddr = 0x00020000;
    uint32_t flashData = 0;
    Clock_Init48MHz();
    LaunchPad_Init();
    Reflectance_Init();
    Spt = Center;
    SysTickInts_Init(48000, 3);
    // These are added so that the program doesn't move forward
    // until we are ready - must press, then release a switch
    while (LaunchPad_Input() == 0);  // wait for touch
    while (LaunchPad_Input());     // wait for release
    Debug_FlashInit();
    EnableInterrupts();
    // going to read "Input" from testData array....
    while (count <= 88) {
        if (DataValid) {
            Input = testData[count];
            DataValid = 0;
            if (Delay >= Spt->delay){
                if (count == 88)
                    break;
                // Decode the current state from address to a value from 0 - 8
                // Using the current state pointer and the starting address of the fsm
                uint32_t *sptAddr = (uint32_t*) &((Spt)->leftMotor);
                int prevState = ((int) sptAddr - (int) fsm) >> 5;

                Spt = Spt->next[Input];       // next depends on input and state
                Delay = 0;
                LeftOut = Spt->leftMotor;
                RightOut = Spt->rightMotor;
                LaunchPad_LED(Spt->LED1);       // optional, debugging heartbeat
                LaunchPad_Output(Spt->LED2);

                // create 32 bits of data to save... prev state, the current Input
                // and the new State LED values
                flashData = ((prevState & 0xFF) << 24) + (Input << 16)
                        + (Spt->LED2 << 8) + (Spt->LED1);
                Flash_Write(romAddr, flashData);
                // move to next ROM address, reset flash data, increment count
                romAddr += 4;
                flashData = 0;
                count++;
            }

        }
    }
    // indicate that routine is finished by turning on all LEDs
    LaunchPad_LED(1);
    LaunchPad_Output(7);
    return 0;
}


/*Run FSM continuously
 1) Output depends on State (display state on LED1, LED2 per slides)
 2) Wait depends on State
 3) Input depends upon values of bits 4,3 from line sensor
 4) Next depends on (Input,State)
 */
int main(void)
{
    Clock_Init48MHz();
    LaunchPad_Init();
    Reflectance_Init();
    Motor_Init();
    // Pick a default initialization value (assume that the robot starts centered over the line)
    Spt = Center;
    Delay = 0;
    msCnt = 0;
    DataValid = 0;
    Input = 3;

    SysTickInts_Init(48000, 3);



    while (LaunchPad_Input() == 0);  // wait for touch
    while (LaunchPad_Input());       // wait for release

    EnableInterrupts();
    Motor_Forward(Spt->leftMotor, Spt->rightMotor);

    while (1)
    {
        // TODO: Write this code per the slides covered in class.
        if(DataValid){
            if (Data == 0xFF)
            {
                Spt = Full_Stop;
                Motor_Stop();
            }
            else
            {
                Input = (Data >> 3) & 0x03;
            }

            DataValid = 0;

            LaunchPad_LED(Spt->LED1);
            LaunchPad_Output(Spt->LED2);
        }
        if(Delay >= Spt->delay){
            Spt = Spt->next[Input];
            if (Spt == Full_Stop)
            {
                Motor_Stop();
            }
            else
            {
                Motor_Forward(Spt->leftMotor, Spt->rightMotor);
            }
            LaunchPad_LED(Spt->LED1);
            LaunchPad_Output(Spt->LED2);
            Delay = 0;
        }

    }
}

