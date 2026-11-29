PROJECT: LAPTOP DETECTIVE – ANDROID SECOND-HAND LAPTOP INSPECTION APP

Act as a senior Android developer, Windows system engineer, cybersecurity specialist, and UI/UX designer.

I want you to build a fully functional application called Laptop Detective.

1. Main objective

I want to inspect second-hand laptops using my Android mobile phone through the same Wi-Fi network or mobile hotspot.

The target laptop will run Windows 10 or Windows 11.

The application should help me identify the laptop's actual hardware specifications, current configuration, battery condition, storage health, Windows installation information, and available evidence of changes made before selling it.

The inspection must be visible and authorized by the laptop owner. Do not implement hidden monitoring, unauthorized access, password collection, or remote command execution.

2. Android application

Build a modern Android application with:

- Native Android interface.
- Laptop discovery on the local Wi-Fi network.
- Manual IP address connection.
- Connection status.
- Start full inspection button.
- Live inspection progress.
- Inspection results dashboard.
- Save and export PDF reports.
- Previous inspection history.

3. Windows inspection program

Create a compatible Windows 10 and Windows 11 inspection agent.

It should provide a visible, read-only local network connection to the Android application.

Inspect:

A. Laptop identity

- Manufacturer.
- Exact laptop model.
- Serial number.
- BIOS version.
- BIOS release date.
- Motherboard information.
- Current computer name.

B. Hardware

- Processor model and generation.
- RAM capacity and configuration.
- Graphics card.
- SSD/HDD model.
- Storage capacity.
- Available storage health information.
- Hardware device information.

C. Battery

- Design capacity.
- Full-charge capacity.
- Battery wear percentage.
- Battery cycle count, if available.
- Battery report.
- Charging status.

D. Windows

- Windows 10/11 edition.
- Build number.
- Installation date.
- Activation status.
- Last boot time.
- Windows update information.
- Available system event history.

E. Shopkeeper modification investigation

I particularly want to investigate whether the shopkeeper has changed the laptop's settings or replaced components.

Check for available evidence of:

- Computer name changes.
- Windows reinstallation or reset.
- New user accounts.
- Administrator accounts.
- Recently installed applications.
- Startup program changes.
- BIOS changes, where historical evidence exists.
- Hardware configuration differences.
- Disk replacement evidence.
- Battery replacement evidence.

Clearly distinguish confirmed findings from possible warning signs. Never claim that a change happened without supporting evidence.

F. Physical inspection checklist

Include a mobile checklist for:

- Display and dead pixels.
- Keyboard.
- Touchpad.
- Webcam.
- Speakers.
- Microphone.
- USB ports.
- HDMI port.
- Wi-Fi.
- Bluetooth.
- Charger.
- Hinges.
- Heating and fan noise.

4. Security requirements

- Use an authorized local network connection.
- No cloud upload of inspection data.
- No password collection.
- No personal file access.
- No hidden background monitoring.
- No remote shell or arbitrary command execution.
- Visible laptop-side inspection process.
- Stop inspection option.
- Restrict connections to the trusted local network.

5. Dashboard design

Create a professional dark-themed dashboard.

Use these result labels:

- PASS – Check passed.
- WARNING – Something needs attention.
- CHECK – More verification required.
- UNAVAILABLE – Windows cannot provide the information.

Display an overall inspection summary.

6. Report generation

Generate a downloadable PDF report containing:

- Laptop identity.
- Hardware specifications.
- Battery condition.
- Storage condition.
- Windows information.
- Suspicious findings and supporting evidence.
- Physical inspection checklist.
- Final buying recommendation.

The final recommendation should be:

- Good to consider.
- Needs further inspection.
- Avoid buying until issues are resolved.

Do not guarantee that a laptop is genuine or defect-free based only on software results.

7. Technology

Use:

- Android: Kotlin and Jetpack Compose.
- Windows agent: PowerShell or C#.
- Local communication: secure HTTP/HTTPS on the local network.
- Data format: JSON.
- Report generation: PDF.

8. Deliverables

I want the actual working source code, not just a design or explanation.

Provide:

1. Complete Android Studio project.
2. Windows inspection agent.
3. Network connection implementation.
4. All required source files.
5. Setup instructions.
6. Debugging instructions.
7. APK build instructions.
8. Windows agent packaging instructions.

Test the application and fix errors before presenting it.

Build it step by step, starting with a working Android-to-Windows connection, then adding the inspection modules.

My ultimate goal: I should be able to stand inside a laptop shop, connect my Android phone to a second-hand laptop through Wi-Fi or hotspot, press one button, inspect the laptop's available information, identify suspicious changes, and generate a complete buying inspection report.
