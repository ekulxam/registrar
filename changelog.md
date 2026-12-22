Registrar 0.2.6
- Add `IMenuScreenRegistrant` and related classes for `MenuScreens$ScreenConstructor`s in 26.4
  - Does not affect versions before 26.4
- Add `ReferenceRegistrant` and `DelayedReferenceRegistrant` which implement `IReferenceRegistrant`, making it easier to create `IReferenceRegistrant`s
  - Classes which implement `IReferenceRegistrant` have had their inheritance changed in accordance