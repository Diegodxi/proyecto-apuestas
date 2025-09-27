// Variables globales
let usuarioLogueado = null;
let partidoSeleccionado = '';
let ligaActual = 'liga1';

// Inicialización cuando el DOM está cargado
document.addEventListener('DOMContentLoaded', function() {
    inicializarSidebar();
    inicializarLigas();
    inicializarModales();
    inicializarApuestas();

    // Agregar efectos visuales
    crearEfectoParticulas();
    animarEstadisticas();
});

// =====================
// MANEJO DEL SIDEBAR
// =====================
function inicializarSidebar() {
    const mobileToggle = document.getElementById('mobileToggle');
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('overlay');
    const mainContent = document.getElementById('mainContent');

    if (mobileToggle) {
        mobileToggle.addEventListener('click', () => {
            sidebar.classList.toggle('active');
            overlay.classList.toggle('active');
            mainContent.classList.toggle('sidebar-open');
        });
    }

    if (overlay) {
        overlay.addEventListener('click', () => {
            sidebar.classList.remove('active');
            overlay.classList.remove('active');
            mainContent.classList.remove('sidebar-open');
        });
    }

    // Cerrar sidebar al hacer clic en un item (mobile)
    const sidebarItems = document.querySelectorAll('.sidebar-item');
    sidebarItems.forEach(item => {
        item.addEventListener('click', () => {
            if (window.innerWidth <= 992) {
                sidebar.classList.remove('active');
                overlay.classList.remove('active');
                mainContent.classList.remove('sidebar-open');
            }
        });
    });

    // Responsive
    window.addEventListener('resize', () => {
        if (window.innerWidth > 992) {
            sidebar.classList.remove('active');
            overlay.classList.remove('active');
            mainContent.classList.remove('sidebar-open');
        }
    });
}

// =====================
// SISTEMA DE LIGAS
// =====================
const ligasData = {
    liga1: {
        nombre: "Liga 1 Perú",
        partidos: [
            {
                local: { nombre: "Universitario", logo: "/img/equipos/uni.png", placeholder: "U" },
                visitante: { nombre: "Alianza Lima", logo: "/img/equipos/Escudo_Alianza_Lima.svg.png", placeholder: "A" },
                // ...resto del partido
            }
        ]
    }
},
    premier: {
        nombre: "Premier League",
        partidos: [
            {
                local: { nombre: "Manchester City", logo: "https://upload.wikimedia.org/wikipedia/en/e/eb/Manchester_City_FC_badge.svg", placeholder: "MCI" },
                visitante: { nombre: "Liverpool", logo: "https://upload.wikimedia.org/wikipedia/en/0/0c/Liverpool_FC.svg", placeholder: "LIV" },
                fecha: "Sáb 15 Abr",
                hora: "10:00 AM",
                probabilidadLocal: 58
            }
        ]
    }
};

function inicializarLigas() {
    const leagueCards = document.querySelectorAll('.league-card');
    leagueCards.forEach(card => {
        card.addEventListener('click', () => {
            const liga = card.getAttribute('data-league');
            if (liga) {
                cambiarLiga(liga);
                // Scroll a la sección de partidos
                const matchesContainer = document.getElementById('matches-container');
                if (matchesContainer) {
                    matchesContainer.scrollIntoView({ behavior: 'smooth' });
                }
            }
        });

        // Efectos hover
        card.addEventListener('mouseenter', () => {
            card.style.transform = 'translateY(-8px) scale(1.02)';
        });

        card.addEventListener('mouseleave', () => {
            card.style.transform = '';
        });
    });
}

function cambiarLiga(nuevaLiga) {
    ligaActual = nuevaLiga;
    const liga = ligasData[nuevaLiga];

    if (!liga) return;

    const matchesTitle = document.getElementById('matches-title');
    const matchesContainer = document.getElementById('matches-container');

    if (matchesTitle) {
        matchesTitle.innerHTML = `<i class="fas fa-futbol"></i> Próximos Partidos - ${liga.nombre}`;
    }

    if (matchesContainer) {
        // Limpiar partidos existentes
        const matchItems = matchesContainer.querySelectorAll('.match-item');
        matchItems.forEach(item => item.remove());

        // Agregar nuevos partidos
        liga.partidos.forEach(partido => {
            const matchItem = crearPartidoHTML(partido);
            matchesContainer.insertBefore(matchItem, matchesContainer.lastElementChild);
        });

        // Re-agregar event listeners
        agregarEventListenersPartidos();
    }
}

function crearPartidoHTML(partido) {
    const matchItem = document.createElement('div');
    matchItem.className = 'match-item';

    const probabilidadVisitante = 100 - partido.probabilidadLocal;
    const placeholderLocal = `https://via.placeholder.com/50x50/20B2AA/ffffff?text=${partido.local.placeholder}`;
    const placeholderVisitante = `https://via.placeholder.com/50x50/0066CC/ffffff?text=${partido.visitante.placeholder}`;

    matchItem.innerHTML = `
        <div class="team-info">
            <img src="${partido.local.logo}" alt="${partido.local.nombre}" class="team-logo"
                 onerror="this.src='${placeholderLocal}'">
            <div class="team-details">
                <div class="team-name-small">${partido.local.nombre}</div>
                <div class="team-status text-success">Local - Favorito ${partido.probabilidadLocal}%</div>
            </div>
        </div>
        <div class="vs-separator">VS</div>
        <div class="team-info">
            <img src="${partido.visitante.logo}" alt="${partido.visitante.nombre}" class="team-logo"
                 onerror="this.src='${placeholderVisitante}'">
            <div class="team-details">
                <div class="team-name-small">${partido.visitante.nombre}</div>
                <div class="team-status text-danger">Visitante - ${probabilidadVisitante}%</div>
            </div>
        </div>
        <div class="match-info">
            <div class="match-date">${partido.fecha}</div>
            <div class="match-hour">${partido.hora}</div>
        </div>
        <button class="bet-button" data-bs-toggle="modal" data-bs-target="#betModal"
                data-match="${partido.local.nombre} vs ${partido.visitante.nombre}">
            Apostar
        </button>
    `;

    return matchItem;
}

// =====================
// SISTEMA DE APUESTAS
// =====================
function inicializarApuestas() {
    const montoInput = document.getElementById('montoApuesta');
    const gananciaPotencial = document.getElementById('gananciaPotencial');
    const confirmarBtn = document.getElementById('confirmarApuesta');
    const modalMatchTitle = document.getElementById('modalMatchTitle');
    const resultado = document.getElementById('resultadoPago');

    // Cuotas base
    const cuotasBase = {
        'Victoria Local': 2.1,
        'Empate': 3.5,
        'Victoria Visitante': 2.8
    };

    // Agregar event listeners a los botones de apostar
    agregarEventListenersPartidos();

    // Calcular ganancia en tiempo real
    if (montoInput) {
        montoInput.addEventListener('input', calcularGanancia);
    }

    const tipoApuestaRadios = document.querySelectorAll('input[name="tipoApuesta"]');
    tipoApuestaRadios.forEach(radio => {
        radio.addEventListener('change', calcularGanancia);
    });

    function calcularGanancia() {
        const monto = parseFloat(montoInput?.value) || 0;
        const tipoApuesta = document.querySelector('input[name="tipoApuesta"]:checked')?.value;

        if (monto > 0 && tipoApuesta && cuotasBase[tipoApuesta]) {
            const ganancia = (monto * cuotasBase[tipoApuesta]).toFixed(2);
            if (gananciaPotencial) {
                gananciaPotencial.textContent = `S/ ${ganancia}`;
            }
        } else {
            if (gananciaPotencial) {
                gananciaPotencial.textContent = 'S/ 0';
            }
        }
    }

    // Confirmar apuesta
    if (confirmarBtn) {
        confirmarBtn.addEventListener('click', () => {
            const monto = parseFloat(montoInput?.value);
            const metodoPago = document.querySelector('input[name="metodoPago"]:checked')?.value;
            const tipoApuesta = document.querySelector('input[name="tipoApuesta"]:checked')?.value;

            // Validaciones
            if (!monto || monto < 10) {
                mostrarResultado('⚠️ Ingresa un monto válido (mínimo S/ 10)', 'orange');
                return;
            }

            if (!metodoPago) {
                mostrarResultado('⚠️ Selecciona un método de pago', 'orange');
                return;
            }

            if (!tipoApuesta) {
                mostrarResultado('⚠️ Selecciona el tipo de apuesta', 'orange');
                return;
            }

            // Simular procesamiento
            mostrarResultado('🔄 Procesando apuesta...', '#20B2AA');

            setTimeout(() => {
                const gananciaTotal = (monto * cuotasBase[tipoApuesta]).toFixed(2);
                mostrarResultado(
                    `✅ ¡Apuesta confirmada!<br>
                     <small>Partido: ${partidoSeleccionado}</small><br>
                     <small>Tipo: ${tipoApuesta}</small><br>
                     <small>Monto: S/ ${monto} | Ganancia potencial: S/ ${gananciaTotal}</small><br>
                     <small>Método: ${metodoPago}</small>`,
                    'lightgreen'
                );

                confettiEffect();
            }, 2000);
        });
    }

    function mostrarResultado(mensaje, color) {
        if (resultado) {
            resultado.innerHTML = mensaje;
            resultado.style.color = color;
        }
    }
}

function agregarEventListenersPartidos() {
    const betButtons = document.querySelectorAll('[data-bs-target="#betModal"]');
    betButtons.forEach(btn => {
        btn.addEventListener('click', () => {
            partidoSeleccionado = btn.getAttribute('data-match');
            const modalMatchTitle = document.getElementById('modalMatchTitle');
            const resultado = document.getElementById('resultadoPago');
            const montoInput = document.getElementById('montoApuesta');
            const gananciaPotencial = document.getElementById('gananciaPotencial');

            if (modalMatchTitle) modalMatchTitle.textContent = partidoSeleccionado;
            if (resultado) resultado.textContent = '';
            if (montoInput) montoInput.value = '';
            if (gananciaPotencial) gananciaPotencial.textContent = 'S/ 0';
        });
    });
}

// =====================
// SISTEMA DE USUARIOS
// =====================
function inicializarModales() {
    // Crear modales si no existen
    if (!document.getElementById('loginModal')) {
        crearModalLogin();
    }
    if (!document.getElementById('registerModal')) {
        crearModalRegistro();
    }

    // Agregar event listeners a botones
    const loginBtn = document.querySelector('.btn-login');
    const registerBtn = document.querySelector('.btn-register');

    if (loginBtn) {
        loginBtn.setAttribute("data-bs-toggle", "modal");
        loginBtn.setAttribute("data-bs-target", "#loginModal");
    }

    if (registerBtn) {
        registerBtn.setAttribute("data-bs-toggle", "modal");
        registerBtn.setAttribute("data-bs-target", "#registerModal");
    }
}

function crearModalLogin() {
    const modalHTML = `
    <div class="modal fade" id="loginModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content bg-dark text-light">
                <div class="modal-header">
                    <h5 class="modal-title">
                        <i class="fas fa-sign-in-alt me-2"></i>Iniciar Sesión
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="text-center mb-4">
                        <div class="user-avatar">
                            <i class="fas fa-user-circle"></i>
                        </div>
                        <h6 class="mt-2">Bienvenido de vuelta</h6>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">
                            <i class="fas fa-user me-2"></i>Usuario
                        </label>
                        <input type="text" class="form-control" id="loginUser" placeholder="Tu usuario">
                    </div>
                    <div class="mb-3">
                        <label class="form-label">
                            <i class="fas fa-lock me-2"></i>Contraseña
                        </label>
                        <input type="password" class="form-control" id="loginPass" placeholder="******">
                    </div>
                    <div id="loginMsg" class="fw-semibold mt-2"></div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button id="confirmLogin" class="btn" style="background-color: var(--primary-color); color: white;">
                        Entrar
                    </button>
                </div>
            </div>
        </div>
    </div>`;
    document.body.insertAdjacentHTML('beforeend', modalHTML);

    // Agregar funcionalidad
    document.getElementById('confirmLogin').addEventListener('click', () => {
        const user = document.getElementById('loginUser').value.trim();
        const pass = document.getElementById('loginPass').value.trim();
        const msg = document.getElementById('loginMsg');

        if (user && pass) {
            msg.textContent = '🔄 Verificando credenciales...';
            msg.style.color = '#20B2AA';

            setTimeout(() => {
                usuarioLogueado = user;
                msg.innerHTML = `✅ ¡Bienvenido ${user}!`;
                msg.style.color = 'lightgreen';

                setTimeout(() => {
                    const modal = bootstrap.Modal.getInstance(document.getElementById('loginModal'));
                    modal.hide();
                    actualizarHeaderUsuario();
                }, 1500);
            }, 1000);
        } else {
            msg.textContent = '⚠️ Ingresa usuario y contraseña válidos';
            msg.style.color = 'orange';
        }
    });
}

function crearModalRegistro() {
    const modalHTML = `
    <div class="modal fade" id="registerModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content bg-dark text-light">
                <div class="modal-header">
                    <h5 class="modal-title">
                        <i class="fas fa-user-plus me-2"></i>Crear Cuenta
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <div class="text-center mb-4">
                        <div class="user-avatar register-avatar">
                            <i class="fas fa-user-plus"></i>
                        </div>
                        <h6 class="mt-2">Únete a Dietano</h6>
                    </div>
                    <div class="mb-3">
                        <input type="text" class="form-control" id="regUser" placeholder="Usuario">
                    </div>
                    <div class="mb-3">
                        <input type="email" class="form-control" id="regEmail" placeholder="Email">
                    </div>
                    <div class="mb-3">
                        <input type="password" class="form-control" id="regPass" placeholder="Contraseña">
                    </div>
                    <div id="regMsg" class="fw-semibold mt-2"></div>
                </div>
                <div class="modal-footer">
                    <button class="btn btn-secondary" data-bs-dismiss="modal">Cancelar</button>
                    <button id="confirmRegister" class="btn btn-success">
                        Registrarse
                    </button>
                </div>
            </div>
        </div>
    </div>`;
    document.body.insertAdjacentHTML('beforeend', modalHTML);

    // Agregar funcionalidad
    document.getElementById('confirmRegister').addEventListener('click', () => {
        const user = document.getElementById('regUser').value.trim();
        const email = document.getElementById('regEmail').value.trim();
        const pass = document.getElementById('regPass').value.trim();
        const msg = document.getElementById('regMsg');

        if (!user || !email || !pass) {
            msg.textContent = '⚠️ Completa todos los campos';
            msg.style.color = 'orange';
            return;
        }

        msg.textContent = '🔄 Creando cuenta...';
        msg.style.color = '#27ae60';

        setTimeout(() => {
            msg.innerHTML = `✅ ¡Cuenta creada!<br><small>Ahora puedes iniciar sesión</small>`;
            msg.style.color = 'lightgreen';

            setTimeout(() => {
                const modal = bootstrap.Modal.getInstance(document.getElementById('registerModal'));
                modal.hide();
            }, 2000);
        }, 1500);
    });
}

function actualizarHeaderUsuario() {
    const headerContainer = document.querySelector('.navbar .d-flex');
    if (headerContainer && usuarioLogueado) {
        headerContainer.innerHTML = `
            <div class="d-flex align-items-center gap-3">
                <div class="user-info d-flex align-items-center gap-2">
                    <i class="fas fa-user-circle fa-2x text-primary"></i>
                    <div>
                        <span class="fw-bold text-light">${usuarioLogueado}</span>
                        <div><small class="text-light">Saldo: S/ 1,250.00</small></div>
                    </div>
                </div>
                <button class="btn btn-sm btn-outline-light" id="logoutBtn">
                    <i class="fas fa-sign-out-alt"></i>
                </button>
            </div>
        `;

        document.getElementById('logoutBtn').addEventListener('click', () => {
            if (confirm('¿Cerrar sesión?')) {
                usuarioLogueado = null;
                location.reload();
            }
        });
    }
}

// =====================
// EFECTOS VISUALES
// =====================
function crearEfectoParticulas() {
    const heroSection = document.querySelector('.hero-section');
    if (!heroSection) return;

    for (let i = 0; i < 20; i++) {
        const particle = document.createElement('div');
        particle.style.cssText = `
            position: absolute;
            width: 4px;
            height: 4px;
            background: rgba(255,255,255,0.3);
            border-radius: 50%;
            pointer-events: none;
            animation: particleFloat ${Math.random() * 10 + 5}s linear infinite;
            left: ${Math.random() * 100}%;
            top: ${Math.random() * 100}%;
            animation-delay: ${Math.random() * 5}s;
        `;
        heroSection.appendChild(particle);
    }
}

function animarEstadisticas() {
    const statNumbers = document.querySelectorAll('.stat-number');
    statNumbers.forEach(stat => {
        const finalValue = parseInt(stat.textContent.replace(/\D/g, ''));
        if (!finalValue) return;

        let currentValue = 0;
        const increment = finalValue / 50;
        const isPercentage = stat.textContent.includes('%');

        const counter = setInterval(() => {
            currentValue += increment;
            if (currentValue >= finalValue) {
                stat.textContent = finalValue + (isPercentage ? '%' : '+');
                clearInterval(counter);
            } else {
                stat.textContent = Math.floor(currentValue) + (isPercentage ? '%' : '+');
            }
        }, 50);
    });
}

function confettiEffect() {
    for (let i = 0; i < 30; i++) {
        const confetti = document.createElement('div');
        confetti.style.cssText = `
            position: fixed;
            width: 8px;
            height: 8px;
            background: ${getRandomColor()};
            top: -10px;
            left: ${Math.random() * 100}vw;
            z-index: 9999;
            pointer-events: none;
            border-radius: 50%;
        `;

        document.body.appendChild(confetti);

        confetti.animate([
            { transform: 'translateY(0px) rotate(0deg)', opacity: 1 },
            { transform: `translateY(100vh) rotate(${Math.random() * 360}deg)`, opacity: 0 }
        ], {
            duration: Math.random() * 2000 + 1000,
            easing: 'ease-out'
        }).addEventListener('finish', () => {
            confetti.remove();
        });
    }
}

function getRandomColor() {
    const colors = ['#20B2AA', '#e74c3c', '#f39c12', '#27ae60', '#3498db'];
    return colors[Math.floor(Math.random() * colors.length)];
}

// =====================
// MANEJO DE ERRORES
// =====================
window.addEventListener('error', (e) => {
    console.error('Error en la aplicación:', e.error);
});

// Agregar animación CSS para partículas
const style = document.createElement('style');
style.textContent = `
@keyframes particleFloat {
    0% { transform: translateY(0px) translateX(0px) rotate(0deg); opacity: 1; }
    100% { transform: translateY(-100px) translateX(50px) rotate(360deg); opacity: 0; }
}

.user-avatar, .register-avatar {
    font-size: 4rem;
    color: var(--primary-color);
}
.register-avatar { color: var(--success-color); }
`;
document.head.appendChild(style);