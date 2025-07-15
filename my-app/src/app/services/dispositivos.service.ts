import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

// Definir la interfaz para el dispositivo
interface Dispositivo {
  id: number;
  nombre: string;
  numeroSerie: string;
  marca: string;
  tipo: string;
  consumoElectrico: number;
  descripcion: string | null;
  garantia: string | null;
  region: string | null; // Se añade la propiedad región
}

@Injectable({
  providedIn: 'root',
})
export class DispositivosService {
  private apiUrl = 'http://localhost:5094/api/Dispositivos'; // Cambiar según tu configuración

  constructor(private http: HttpClient) {}

  // Método para registrar un dispositivo
  registrarDispositivo(dispositivo: any): Observable<any> {
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
    });
    return this.http.post<any>(`${this.apiUrl}`, dispositivo, { headers });
  }

  // Método para verificar si el nombre ya está registrado
  verificarNombre(nombre: string): Observable<any> {
    const url = `${this.apiUrl}/verificarNombre?nombre=${nombre}`;
    return this.http.get<any>(url);
  }

  // Método para verificar si el número de serie ya está registrado
  verificarSerie(numeroserie: string): Observable<any> {
    const url = `${this.apiUrl}/verificarSerie?numeroserie=${numeroserie}`;
    return this.http.get<any>(url);
  }

  // Método para verificar si el tipo de dispositivo ya está registrado
  verificarTipo(tipo: string): Observable<Dispositivo> {
    const url = `${this.apiUrl}/bytipo/${tipo}`;
    return this.http.get<Dispositivo>(url);
  }

  // Método para obtener dispositivos por región
  getDispositivosByRegion(region: string): Observable<Dispositivo[]> {
    const url = `${this.apiUrl}/byRegion/${region}`;
    return this.http.get<Dispositivo[]>(url);
  }

  // Método para actualizar la descripción y la garantía de todos los dispositivos con el mismo tipo
  actualizarDescripcionGarantia(tipo: string, descripcion: string, garantia: string): Observable<any> {
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
    });

    // Crear el cuerpo del request para el PUT con la nueva descripción y garantía
    const body = {
      descripcion: descripcion,
      garantia: garantia
    };

    // Hacemos el PUT con los datos actualizados para todos los dispositivos con el mismo tipo
    return this.http.put<any>(`${this.apiUrl}/updateByTipo/${tipo}`, body, { headers });
  }
  
  getAllDevices(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}`);
  }
}
