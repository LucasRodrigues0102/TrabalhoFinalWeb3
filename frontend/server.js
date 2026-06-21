const express = require('express');
const axios = require('axios');
const path = require('path');

const app = express();
const PORT = 3000;
const USER_SERVICE = 'http://localhost:8081';

app.use(express.urlencoded({ extended: true }));
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// ─── Páginas ────────────────────────────────────────────────────────────────

// GET / -> tela de e-mail
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// GET /verify -> tela de código
app.get('/verify', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'verify.html'));
});

// GET /register -> tela de cadastro de nome/cargo
app.get('/register', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'register.html'));
});

// GET /dashboard -> dashboard protegido
app.get('/dashboard', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'dashboard.html'));
});

// ─── Fluxo de autenticação ───────────────────────────────────────────────────

// POST /send-code -> solicita código ao User Service
app.post('/send-code', async (req, res) => {
    const { email } = req.body;
    try {
        await axios.post(`${USER_SERVICE}/auth/request-code`, { email });
        res.redirect(`/verify?email=${encodeURIComponent(email)}`);
    } catch (error) {
        res.redirect(`/?erro=Erro ao enviar o codigo. Tente novamente.`);
    }
});

// POST /verify-code -> valida código, salva token e redireciona para /register
app.post('/verify-code', async (req, res) => {
    const { email, codigo } = req.body;
    try {
        const response = await axios.post(`${USER_SERVICE}/auth/verify-code`, { email, codigo });
        const token = response.data.token;
        // Armazena o token no sessionStorage e redireciona para cadastro de perfil
        res.send(`
            <script>
                sessionStorage.setItem('token', '${token}');
                window.location.href = '/register';
            </script>
        `);
    } catch (error) {
        res.redirect(`/verify?email=${encodeURIComponent(email)}&erro=Codigo invalido ou expirado.`);
    }
});

// ─── Proxy para o User Service (chamadas autenticadas) ───────────────────────

// POST /api/update-profile -> proxy para POST /users/update-profile
app.post('/api/update-profile', async (req, res) => {
    const authHeader = req.headers['authorization'];
    try {
        const response = await axios.post(`${USER_SERVICE}/users/update-profile`, req.body, {
            headers: { Authorization: authHeader }
        });
        res.json(response.data);
    } catch (error) {
        const status = error.response?.status || 500;
        res.status(status).json(error.response?.data || { message: 'Erro interno' });
    }
});

// GET /api/protected -> proxy para GET /users/test/customer
app.get('/api/protected', async (req, res) => {
    const authHeader = req.headers['authorization'];
    try {
        const response = await axios.get(`${USER_SERVICE}/users/test/customer`, {
            headers: { Authorization: authHeader }
        });
        res.send(response.data);
    } catch (error) {
        const status = error.response?.status || 500;
        res.status(status).send(error.response?.data || 'Erro interno');
    }
});

// GET /api/me -> proxy para GET /users/me
app.get('/api/me', async (req, res) => {
    const authHeader = req.headers['authorization'];
    try {
        const response = await axios.get(`${USER_SERVICE}/users/me`, {
            headers: { Authorization: authHeader }
        });
        res.json(response.data);
    } catch (error) {
        const status = error.response?.status || 500;
        res.status(status).json(error.response?.data || { message: 'Erro interno' });
    }
});

// ────────────────────────────────────────────────────────────────────────────

app.listen(PORT, () => {
    console.log(`Frontend rodando em http://localhost:${PORT}`);
});
