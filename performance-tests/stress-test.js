import http from 'k6/http';
import { check } from 'k6';
import { FormData } from 'https://jslib.k6.io/formdata/0.0.2/index.js';

export const options = {
    stages: [
        { duration: '10s', target: 100 },
        { duration: '30s', target: 500 },
        { duration: '10s', target: 0 },
    ],
};

const pdfFile = open('./dummy.pdf', 'b');

export function setup() {
    const url = 'http://host.docker.internal:8082/realms/lexkeep-realm/protocol/openid-connect/token';
    const payload = {
        client_id: 'erp-gestionale',
        client_secret: '<INSERISCI_SECRET_QUI>',
        grant_type: 'client_credentials'
    };
    const params = {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    };

    const res = http.post(url, payload, params);
    let token = '';
    
    if (res.status === 200) {
        token = res.json('access_token');
    } else {
        console.error(`Setup failed! Status: ${res.status}. Response: ${res.body}`);
    }
    
    return { token: token };
}

export default function (data) {
    if (!data.token) {
        console.error("No token available in execution phase!");
        return;
    }

    const fd = new FormData();
    // Allega file pdf
    fd.append('file', { data: new Uint8Array(pdfFile).buffer, filename: 'dummy.pdf', content_type: 'application/pdf' });
    
    // Allega metadati randomizzando externalDocumentId
    const metadata = {
        externalDocumentId: `doc-${Date.now()}-${Math.floor(Math.random() * 100000)}`,
        title: 'Documento Test di Carico',
        type: 'TEST'
    };
    fd.append('metadata', JSON.stringify(metadata), 'application/json');

    const params = {
        headers: {
            'Authorization': `Bearer ${data.token}`,
            'Content-Type': `multipart/form-data; boundary=${fd.boundary}`
        },
    };

    const res = http.post('http://host.docker.internal:8080/api/v1/sip', fd.body(), params);

    const is202 = check(res, {
        'status is 202': (r) => r.status === 202,
    });

    if (!is202) {
         console.error(`Request failed! Status: ${res.status}. Body: ${res.body}`);
    }
}
