import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private apiUrl = 'http://localhost:5094/api/Clientes/stats';
  private dispositivosApiUrl = 'http://localhost:5094/api/Dispositivos';

  constructor(private http: HttpClient) {}

  getAverageDevicesPerUser(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/average-devices`);
  }

  getTotalDevices(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/total-devices`);
  }

  getTotalDevicesByRegion(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/total-devices-by-region`);
  }

  getDevicesList(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/devices-list`);
  }
  getUnassignedDevices(): Observable<any[]> {
    return this.http.get<any[]>(`${this.dispositivosApiUrl}`);
  }
}
