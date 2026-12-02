export interface UserProfile {
  uid: string;
  nom: string;
  email: string;
  dateCreation: string;
  budgetMensuel: number;
  fcmToken?: string;
}
