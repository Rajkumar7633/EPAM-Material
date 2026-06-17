export default function SignInModal({ onClose, onSignIn, onCreateAccount }) {
  return (
    <div
      className="fixed inset-0 flex items-center justify-center z-50"
      style={{ backgroundColor: 'rgba(0,0,0,0.25)', backdropFilter: 'blur(2px)' }}
      onClick={(e) => e.target === e.currentTarget && onClose()}
    >
      <div className="bg-white rounded-2xl shadow-2xl p-8 w-full max-w-sm mx-4 relative">
        <button
          onClick={onClose}
          className="absolute top-4 right-4 text-gray-400 hover:text-gray-600 transition-colors"
        >
          <svg viewBox="0 0 24 24" className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2">
            <line x1="18" y1="6" x2="6" y2="18" />
            <line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>

        <div className="flex items-center gap-2 mb-5">
          <svg viewBox="0 0 24 24" className="w-7 h-7 text-[#027EAC]" fill="currentColor">
            <path d="M20 6h-2.18c.07-.44.18-.88.18-1.36C18 2.98 16.02 1 13.5 1h-3C8.02 1 6 2.98 6 4.64c0 .48.11.92.18 1.36H4c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2v1c0 .55.45 1 1 1s1-.45 1-1v-1h12v1c0 .55.45 1 1 1s1-.45 1-1v-1c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2zm-9.5-3h3C14.88 3 16 3.97 16 4.64v1.36H8V4.64C8 3.97 9.12 3 10.5 3zM4 19V8h16v11H4z" />
          </svg>
          <span className="font-bold text-gray-900 text-base">Travel Agency</span>
        </div>

        <p className="text-gray-700 text-sm mb-6">
          To book a tour please sign in or create an account
        </p>

        <div className="flex flex-col gap-3">
          <button
            onClick={onSignIn}
            className="w-full bg-[#027EAC] text-white rounded-lg py-3 font-medium text-sm hover:bg-[#025e82] transition-colors"
          >
            Sign in
          </button>
          <button
            onClick={onCreateAccount}
            className="w-full border border-[#027EAC] text-[#027EAC] rounded-lg py-3 font-medium text-sm hover:bg-[#027EAC] hover:text-white transition-colors"
          >
            Create an account
          </button>
        </div>
      </div>
    </div>
  );
}
