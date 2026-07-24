import { Role, UserModel } from "../../../user/user.model";
import { Test } from "../../laboratorist/test/test.model";
import { Medicine } from "../../pharmacist/medicine/medicine.model";

export class Prescription {
    id!: number;
    prescriptionDate!: Date;
    notes!: string;
    status!: string;
    createdAt!: Date;
    updatedAt!: Date;

    test!: Test;
    doctor!: UserModel;

    medicine: Medicine[] = [];
    medicines: Medicine[] = [];
    TestEntityList: Test[] = [];

    patient!: UserModel;

}

