/**
 * Main Application Bootstrap & Screen Router
 */

const AppRouter = {
  currentScreen: 'home-screen',

  navigateTo(screenId) {
    const isBack = screenId === 'home-screen' && this.currentScreen !== 'home-screen';
    document.querySelectorAll('.view-screen').forEach(el => {
      el.classList.remove('active', 'anim-forward', 'anim-back');
    });
    const target = document.getElementById(screenId);
    if (target) {
      // Force reflow để animation chạy mượt lại mỗi lần chuyển màn
      void target.offsetWidth;
      target.classList.add('active', isBack ? 'anim-back' : 'anim-forward');
      this.currentScreen = screenId;
      window.scrollTo({ top: 0, behavior: 'smooth' });

      // Kích hoạt render dữ liệu tương ứng
      if (screenId === 'home-screen') AppController.renderHome();
      else if (screenId === 'gpa-screen') AppController.renderGpaScreen();
      else if (screenId === 'progress-screen') AppController.renderProgressScreen();
      else if (screenId === 'training-screen') AppController.renderTrainingScreen();
      else if (screenId === 'scholarship-screen') AppController.renderScholarshipScreen();
    }
  }
};

window.addEventListener('DOMContentLoaded', () => {
  // 1. Khởi tạo Controller
  AppController.init();

  // 2. Đăng ký Service Worker để chạy Offline 100%
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').catch(err => {
      console.log('SW registration note:', err);
    });
  }

  // 3. Xử lý PWA Install Prompt (cho Android Chrome)
  let deferredPrompt;
  window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    deferredPrompt = e;
    const banner = document.getElementById('pwa-install-banner');
    if (banner) banner.style.display = 'flex';
  });

  const installBtn = document.getElementById('btn-pwa-install');
  if (installBtn) {
    installBtn.addEventListener('click', async () => {
      if (deferredPrompt) {
        deferredPrompt.prompt();
        const { outcome } = await deferredPrompt.userChoice;
        if (outcome === 'accepted') {
          document.getElementById('pwa-install-banner').style.display = 'none';
        }
        deferredPrompt = null;
      }
    });
  }

  // Nhận diện iOS Safari để hướng dẫn Add to Home Screen
  const isIos = () => {
    const userAgent = window.navigator.userAgent.toLowerCase();
    return /iphone|ipad|ipod/.test(userAgent);
  };
  const isInStandaloneMode = () => ('standalone' in window.navigator) && (window.navigator.standalone);

  if (isIos() && !isInStandaloneMode()) {
    const iosBanner = document.getElementById('ios-install-banner');
    if (iosBanner) iosBanner.style.display = 'block';
  }
});
