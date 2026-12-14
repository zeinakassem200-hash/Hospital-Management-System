{
  "1010": {
    "Vitals": {
      "bloodPreesure": "120/80",
      "temperature": 36.8,
      "oxygenPercentage": 98,
      "heartRate": 72
    },
    "diagnosis": "Mild hypertension",
    "note": "Routine checkup",
    "Appointments": [
      {
        "Id": "APT-01",
        "status": "Completed",
        "date": "21/11/2026",
        "Doctor": "Dr. Sarah Ali"
      }
    ]
  }
} 

// make Date seperate from parser
// decouple parsing across specific classes  ex/ appointmentParser , VitalsParser 
// make sure json names match data fields
// add implementation for changing updating vitals , appointments ,..
// management classes 
//validations with throwing exceptions