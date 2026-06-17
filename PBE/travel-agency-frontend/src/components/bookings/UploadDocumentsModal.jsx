import { useState, useRef, useEffect } from 'react';
import { uploadBookingDocuments, getDocumentViewUrls, deleteBookingDocument } from '../../api/bookings';

// ── Constants ────────────────────────────────────────────────────────────────
const MAX_FILE_SIZE = 200 * 1024; // 200 KB
const ACCEPTED_TYPES = ['application/pdf', 'image/jpeg', 'image/jpg'];
const ACCEPTED_EXT_LABEL = 'PDF or JPEG, max 200 KB';

// ── Icons ────────────────────────────────────────────────────────────────────
function UploadIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-8 h-8 text-gray-400 mb-2" fill="none" stroke="currentColor" strokeWidth="1.5">
      <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
      <polyline points="17 8 12 3 7 8" />
      <line x1="12" y1="3" x2="12" y2="15" />
    </svg>
  );
}

function CloseIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5" fill="none" stroke="currentColor" strokeWidth="2">
      <line x1="18" y1="6" x2="6" y2="18" />
      <line x1="6" y1="6" x2="18" y2="18" />
    </svg>
  );
}

function FileIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5 flex-shrink-0 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="1.5">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
      <polyline points="14 2 14 8 20 8" />
    </svg>
  );
}

function TrashIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4" fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="3 6 5 6 21 6" />
      <path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6" />
      <path d="M10 11v6M14 11v6M9 6V4h6v2" />
    </svg>
  );
}

function CheckCircleIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-5 h-5 text-green-500 flex-shrink-0" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
      <polyline points="22 4 12 14.01 9 11.01" />
    </svg>
  );
}

function LinkIcon() {
  return (
    <svg viewBox="0 0 24 24" className="w-4 h-4 flex-shrink-0 text-[#027EAC]" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71" />
      <path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71" />
    </svg>
  );
}

// ── Helpers ──────────────────────────────────────────────────────────────────
function formatSize(bytes) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(0)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

function validateFile(file) {
  if (!ACCEPTED_TYPES.includes(file.type)) {
    return `"${file.name}" must be a PDF or JPEG file.`;
  }
  if (file.size > MAX_FILE_SIZE) {
    return `"${file.name}" exceeds 200 KB (${formatSize(file.size)}).`;
  }
  return null;
}

/**
 * Build tab labels from booking.passengers + "Payment confirmation".
 */
function buildTabs(booking) {
  const passengers = booking?.passengers;
  if (passengers && passengers.length > 0) {
    return [
      ...passengers.map((p) => `Passport – ${(p.firstName || '')} ${(p.lastName || '')}`.trim()),
      'Payment confirmation',
    ];
  }
  const guestsStr = booking?.tourDetails?.guests || '';
  const name = guestsStr.replace(/\s*\([^)]*\)\s*$/, '').trim() || 'Passenger';
  return [`Passport – ${name}`, 'Payment confirmation'];
}

/** Shorten a long S3 URL to something displayable */
function shortenUrl(url) {
  try {
    const parts = new URL(url).pathname.split('/');
    return parts[parts.length - 1] || url;
  } catch {
    return url;
  }
}

// ── Component ─────────────────────────────────────────────────────────────────
/**
 * UploadDocumentsModal
 * Props:
 *  booking  – { id, passengers, tourDetails, documentUrls }
 *  onClose  – () => void
 *  onSaved  – (urls: string[]) => void   called with S3 URLs after successful save
 */
export default function UploadDocumentsModal({ booking, onClose, onSaved }) {
  const tabs = buildTabs(booking);
  const existingUrls = booking?.documentUrls || [];

  const [activeTab, setActiveTab] = useState(0);
  const [filesByTab, setFilesByTab] = useState(() =>
    Object.fromEntries(tabs.map((_, i) => [i, []]))
  );
  const [validationErrors, setValidationErrors] = useState([]);
  const [dragging, setDragging] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState('');
  const fileInputRef = useRef(null);

  // Pre-signed URLs fetched from backend on modal open
  const [viewDocs, setViewDocs] = useState([]);
  const [viewLoading, setViewLoading] = useState(false);
  const [deletingKey, setDeletingKey] = useState(null);

  useEffect(() => {
    if (existingUrls.length > 0 && booking?.id) {
      setViewLoading(true);
      getDocumentViewUrls(booking.id)
        .then(setViewDocs)
        .catch(() => setViewDocs([]))
        .finally(() => setViewLoading(false));
    }
  }, [booking?.id]);

  const currentFiles = filesByTab[activeTab] || [];
  // Save only enabled when EVERY tab has at least one file
  const allTabsFilled = tabs.every((_, i) => (filesByTab[i] || []).length > 0);

  function addFiles(rawFiles) {
    const errors = [];
    const valid = [];
    Array.from(rawFiles).forEach((f) => {
      const err = validateFile(f);
      if (err) errors.push(err);
      else valid.push(f);
    });
    setValidationErrors(errors);
    if (valid.length > 0) {
      setFilesByTab((prev) => ({
        ...prev,
        [activeTab]: [...(prev[activeTab] || []), ...valid],
      }));
    }
  }

  function removeFile(idx) {
    setValidationErrors([]);
    setFilesByTab((prev) => {
      const updated = [...(prev[activeTab] || [])];
      updated.splice(idx, 1);
      return { ...prev, [activeTab]: updated };
    });
  }

  function handleDrop(e) {
    e.preventDefault();
    setDragging(false);
    if (e.dataTransfer.files.length) addFiles(e.dataTransfer.files);
  }

  async function handleSave() {
    if (!allTabsFilled || saving) return;
    setSaving(true);
    setSaveError('');
    try {
      // Rename files based on their tab name so S3 stores meaningful filenames
      const renamedFiles = [];
      tabs.forEach((tabName, tabIdx) => {
        const tabFiles = filesByTab[tabIdx] || [];
        tabFiles.forEach((file, fileIdx) => {
          const ext = file.name.split('.').pop() || 'pdf';
          const cleanTabName = tabName.replace(/\s*[–—]\s*/g, '-').replace(/[^a-zA-Z0-9\s\-]/g, '').trim().replace(/\s+/g, '_');
          const newName = tabFiles.length > 1
            ? `${cleanTabName}_${fileIdx + 1}.${ext}`
            : `${cleanTabName}.${ext}`;
          const renamedFile = new File([file], newName, { type: file.type });
          renamedFiles.push(renamedFile);
        });
      });

      if (booking?.id) {
        const result = await uploadBookingDocuments(booking.id, renamedFiles);
        onSaved?.(result.documentUrls || []);
      } else {
        onSaved?.([]);
      }
      onClose();
    } catch (err) {
      const raw = err.message || '';
      // Strip any backend/S3-specific detail; show a clean user-friendly message
      const friendly = raw
        .replace(/s3[^.;,]*/gi, '')
        .replace(/bucket[^.;,]*/gi, '')
        .replace(/\s{2,}/g, ' ')
        .trim();
      setSaveError(friendly || 'Upload failed. Please try again.');
    } finally {
      setSaving(false);
    }
  }

  async function handleDeleteDoc(e, key) {
    e.preventDefault();
    e.stopPropagation();
    if (!window.confirm('Delete this document? This cannot be undone.')) return;
    setDeletingKey(key);
    try {
      const result = await deleteBookingDocument(booking.id, key);
      setViewDocs((prev) => prev.filter((d) => d.key !== key));
      onSaved?.(result.documentUrls || [], { deleted: true });
    } catch (err) {
      alert(err.message || 'Delete failed');
    } finally {
      setDeletingKey(null);
    }
  }

  function handleBackdrop(e) {
    if (e.target === e.currentTarget) onClose();
  }

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-sm"
      onMouseDown={handleBackdrop}
    >
      <div className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl mx-4 flex flex-col overflow-hidden max-h-[90vh]">

        {/* Header */}
        <div className="flex items-center justify-between px-6 pt-6 pb-4 border-b border-gray-100 flex-shrink-0">
          <h2 className="text-xl font-bold text-[#0B3857]">
            {existingUrls.length > 0 ? 'Update documents' : 'Upload documents'}
          </h2>
          <button onClick={onClose} className="p-1.5 rounded-lg hover:bg-gray-100 text-gray-400 transition-colors">
            <CloseIcon />
          </button>
        </div>

        {/* Body */}
        <div className="flex flex-1 overflow-hidden min-h-[340px]">

          {/* Left tabs */}
          <div className="w-60 flex-shrink-0 border-r border-gray-100 py-2 overflow-y-auto">
            {tabs.map((tab, idx) => {
              const isActive = activeTab === idx;
              const hasFiles = (filesByTab[idx] || []).length > 0;
              return (
                <button
                  key={tab}
                  onClick={() => { setActiveTab(idx); setValidationErrors([]); }}
                  className="w-full text-left px-5 py-3 transition-colors"
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className={`text-sm leading-snug ${isActive ? 'font-bold text-[#0B3857]' : 'font-medium text-gray-400'}`}>
                      {tab}
                    </span>
                    {hasFiles && <CheckCircleIcon />}
                  </div>
                  {isActive && <div className="mt-1.5 h-0.5 bg-[#027EAC] rounded-full" />}
                </button>
              );
            })}
          </div>

          {/* Right upload area */}
          <div className="flex-1 p-5 flex flex-col gap-3 overflow-y-auto">
            <p className="text-sm font-bold text-[#0B3857]">Add attachments</p>

            {/* Drop zone */}
            <div
              onDrop={handleDrop}
              onDragOver={(e) => { e.preventDefault(); setDragging(true); }}
              onDragLeave={() => setDragging(false)}
              onClick={() => fileInputRef.current?.click()}
              className={`border-2 border-dashed rounded-xl flex flex-col items-center justify-center cursor-pointer transition-colors py-8 ${dragging ? 'border-[#027EAC] bg-[#e8f4f8]' : 'border-gray-200 hover:border-[#027EAC] hover:bg-gray-50'}`}
            >
              <UploadIcon />
              <p className="text-sm text-gray-500 font-medium">Click to upload or drag and drop</p>
              <p className="text-xs text-gray-400 mt-1">{ACCEPTED_EXT_LABEL}</p>
              <input
                ref={fileInputRef}
                type="file"
                multiple
                accept=".pdf,.jpg,.jpeg"
                className="hidden"
                onChange={(e) => { if (e.target.files?.length) addFiles(e.target.files); e.target.value = ''; }}
              />
            </div>

            {/* Validation errors */}
            {validationErrors.length > 0 && (
              <div className="space-y-1 bg-red-50 rounded-lg px-3 py-2">
                {validationErrors.map((err, i) => (
                  <p key={i} className="text-xs text-red-600">{err}</p>
                ))}
              </div>
            )}

            {/* "All tabs needed" reminder */}
            {!allTabsFilled && (
              <p className="text-xs text-amber-600 bg-amber-50 rounded-lg px-3 py-2">
                Please add a document to <strong>every</strong> tab before saving.
              </p>
            )}

            {/* File list for active tab */}
            {currentFiles.length > 0 && (
              <div className="space-y-1 mt-1">
                {currentFiles.map((file, idx) => (
                  <div key={idx} className="flex items-center gap-3 px-2 py-2 rounded-lg hover:bg-gray-50">
                    <FileIcon />
                    <div className="flex-1 min-w-0">
                      <p className="text-sm font-medium text-gray-800 truncate">{file.name}</p>
                      <p className="text-xs text-gray-400">{formatSize(file.size)}</p>
                    </div>
                    <button
                      onClick={(e) => { e.stopPropagation(); removeFile(idx); }}
                      className="text-gray-400 hover:text-red-500 transition-colors flex-shrink-0 p-1 rounded"
                    >
                      <TrashIcon />
                    </button>
                  </div>
                ))}
              </div>
            )}

            {/* inline clear for save error when user re-tries */}

            {/* ── Previously uploaded documents viewer ── */}
            {existingUrls.length > 0 && (
              <div className="mt-4 pt-3 border-t border-gray-100">
                <p className="text-xs font-bold text-[#0B3857] mb-2">
                  Previously uploaded ({existingUrls.length})
                </p>
                {viewLoading ? (
                  <p className="text-xs text-gray-400 px-2">Loading links…</p>
                ) : (
                  <div className="space-y-1">
                    {viewDocs.length > 0 ? viewDocs.map((doc, i) => (
                      <div key={i} className="flex items-center gap-2 px-2 py-1.5 rounded-lg hover:bg-[#e8f4f8] group">
                        <a
                          href={doc.presignedUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="flex items-center gap-2 flex-1 min-w-0"
                        >
                          <LinkIcon />
                          <span className="text-xs text-[#027EAC] group-hover:underline truncate">
                            {doc.filename || doc.key}
                          </span>
                          <span className="text-xs text-gray-400 flex-shrink-0">View ↗</span>
                        </a>
                        <button
                          onClick={(e) => handleDeleteDoc(e, doc.key)}
                          disabled={deletingKey === doc.key}
                          title="Delete from S3"
                          className="flex-shrink-0 p-1 rounded text-gray-300 hover:text-red-500 transition-colors disabled:opacity-50"
                        >
                          {deletingKey === doc.key
                            ? <span className="text-xs">…</span>
                            : <TrashIcon />}
                        </button>
                      </div>
                    )) : existingUrls.map((url, i) => (
                      // fallback: show raw keys (shouldn't normally reach here)
                      <p key={i} className="text-xs text-gray-400 px-2 truncate">{url}</p>
                    ))}
                  </div>
                )}
              </div>
            )}
          </div>
        </div>

        {/* Footer */}
        <div className="flex-shrink-0 border-t border-gray-100">
          {/* Upload error banner */}
          {saveError && (
            <div className="flex items-start gap-3 mx-6 mt-4 px-4 py-3 bg-red-50 border border-red-200 rounded-xl">
              <svg viewBox="0 0 24 24" className="w-5 h-5 text-red-500 flex-shrink-0 mt-0.5" fill="none" stroke="currentColor" strokeWidth="2">
                <circle cx="12" cy="12" r="10" />
                <line x1="12" y1="8" x2="12" y2="12" />
                <line x1="12" y1="16" x2="12.01" y2="16" />
              </svg>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-semibold text-red-700">Upload failed</p>
                <p className="text-xs text-red-600 mt-0.5">{saveError}</p>
              </div>
              <button
                onClick={() => setSaveError('')}
                className="flex-shrink-0 text-red-400 hover:text-red-600 transition-colors"
                title="Dismiss"
              >
                <CloseIcon />
              </button>
            </div>
          )}
        <div className="flex justify-end gap-3 px-6 py-4">
          <button
            onClick={onClose}
            className="px-6 py-2 border border-gray-200 text-gray-600 rounded-xl text-sm font-medium hover:bg-gray-50 transition-colors"
          >
            Cancel
          </button>
          <button
            onClick={handleSave}
            disabled={!allTabsFilled || saving}
            className={`px-6 py-2 rounded-xl text-sm font-bold transition-colors ${allTabsFilled && !saving ? 'bg-[#015878] text-white hover:bg-[#027EAC] cursor-pointer' : 'bg-[#a8cfe0] text-white cursor-not-allowed'}`}
          >
            {saving ? 'Uploading…' : 'Save'}
          </button>
        </div>
        </div>
      </div>
    </div>
  );
}
