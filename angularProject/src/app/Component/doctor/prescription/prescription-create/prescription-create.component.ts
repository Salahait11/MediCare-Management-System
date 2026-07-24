import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Prescription } from '../prescription.model';
import { PrescriptionService } from '../prescription.service';
import { Role, UserModel } from '../../../../user/user.model';
import { Medicine } from '../../../pharmacist/medicine/medicine.model';
import { Test } from '../../../laboratorist/test/test.model';
import { UserService } from '../../../../user/user.service';
import { MedicineService } from '../../../pharmacist/medicine/medicine.service';
import { TestService } from '../../../laboratorist/test/test.service';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { AuthService } from '../../../../security/service/auth.service';

@Component({
  selector: 'app-prescription-create',
  templateUrl: './prescription-create.component.html',
  styleUrls: ['./prescription-create.component.css']
})
export class PrescriptionCreateComponent implements OnInit {

  prescription: Prescription = new Prescription();
  medicines: Medicine[] = [];
  selectedMedicine: Medicine | null = null;
  selectedMedicines: Medicine[] = [];

  tests: Test[] = [];
  selectedTest: Test | null = null;
  selectedTests: Test[] = [];

  patients: UserModel[] = [];
  selectedUser: UserModel | null = null;

  loadingPatients = false;
  loadingMedicines = false;
  loadingTests = false;
  saving = false;

  constructor(
    private prescriptionService: PrescriptionService,
    private userService: UserService,
    private medicineService: MedicineService,
    private testService: TestService,
    private authService: AuthService,
    private toast: ToastService,
    private route: ActivatedRoute,
    private router: Router
  ) { }

  ngOnInit(): void {
    this.loadPatients();
    this.loadMedicines();
    this.loadTests();
  }

  loadPatients(): void {
    this.loadingPatients = true;
    this.userService.findUsersByRole('PATIENT', { page: 0, size: 500 }).subscribe({
      next: (response: ApiResponse) => {
        if (response.successful && response.data) {
          const list = response.data['PATIENT'] || response.data['users'];
          if (Array.isArray(list)) {
            this.patients = list;
          }
          this.preselectPatientFromQuery();
        }
        this.loadingPatients = false;
      },
      error: () => {
        this.loadingPatients = false;
      }
    });
  }

  private preselectPatientFromQuery(): void {
    const qPatientId = this.route.snapshot.queryParamMap.get('patientId');
    if (qPatientId && this.patients.length) {
      const pId = Number(qPatientId);
      const found = this.patients.find(p => p.id === pId);
      if (found) {
        this.selectedUser = found;
        this.prescription.patient = found;
      }
    }
  }

  loadMedicines(): void {
    this.loadingMedicines = true;
    this.medicineService.getAllMedicines().subscribe({
      next: (response: ApiResponse) => {
        if (response.successful && response.data) {
          const list = response.data['medicines'] || response.data;
          if (Array.isArray(list)) {
            this.medicines = list;
          }
        }
        this.loadingMedicines = false;
      },
      error: () => {
        this.loadingMedicines = false;
      }
    });
  }

  loadTests(): void {
    this.loadingTests = true;
    this.testService.getAllTests().subscribe({
      next: (response: ApiResponse) => {
        if (response.successful && response.data) {
          const list = response.data['tests'] || response.data;
          if (Array.isArray(list)) {
            this.tests = list;
          }
        }
        this.loadingTests = false;
      },
      error: () => {
        this.loadingTests = false;
      }
    });
  }

  onUserSelect(): void {
    if (this.selectedUser) {
      this.prescription.patient = this.selectedUser;
    }
  }

  onMedicineSelect(): void {
    if (this.selectedMedicine) {
      if (!this.selectedMedicines.some(m => m.id === this.selectedMedicine?.id)) {
        this.selectedMedicines.push(this.selectedMedicine);
      }
      this.selectedMedicine = null;
    }
  }

  onTestSelect(): void {
    if (this.selectedTest) {
      if (!this.selectedTests.some(t => t.id === this.selectedTest?.id)) {
        this.selectedTests.push(this.selectedTest);
      }
      this.selectedTest = null;
    }
  }

  removeMedicine(index: number): void {
    this.selectedMedicines.splice(index, 1);
  }

  removeTest(index: number): void {
    this.selectedTests.splice(index, 1);
  }

  createPrescription(): void {
    if (!this.selectedUser || !this.selectedUser.id) {
      this.toast.warning('Veuillez sélectionner un patient');
      return;
    }
    if (!this.selectedMedicines.length && !this.selectedTests.length) {
      this.toast.warning('Veuillez ajouter au moins un médicament ou un examen médical');
      return;
    }

    this.saving = true;
    this.prescription.patient = this.selectedUser;
    this.prescription.medicines = this.selectedMedicines;
    this.prescription.medicine = this.selectedMedicines;
    this.prescription.TestEntityList = this.selectedTests;
    if (this.selectedTests.length > 0) {
      this.prescription.test = this.selectedTests[0];
    }

    const currentUser = this.authService.getStoredUser();
    if (currentUser) {
      this.prescription.doctor = currentUser;
    }

    this.prescriptionService.createPrescription(this.prescription).subscribe({
      next: (res: ApiResponse) => {
        this.saving = false;
        if (res?.successful) {
          this.toast.success('Ordonnance médicale créée avec succès !');
          this.router.navigate(['/prescriptions']);
        } else {
          this.toast.error(res?.message || 'Erreur lors de la création de l\'ordonnance');
        }
      },
      error: (err) => {
        this.saving = false;
        this.toast.error(err?.error?.message || 'Erreur lors de la création de l\'ordonnance');
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/prescriptions']);
  }
}
