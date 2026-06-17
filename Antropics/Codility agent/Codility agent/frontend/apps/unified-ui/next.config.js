/** @type {import('next').NextConfig} */
const nextConfig = {
  reactStrictMode: true,
  swcMinify: true,
  async rewrites() {
    return [
      {
        source: '/admin/:path*',
        destination: '/admin/:path*',
      },
      {
        source: '/candidate/:path*',
        destination: '/candidate/:path*',
      },
      {
        source: '/assessment/:path*',
        destination: '/assessment/:path*',
      },
    ];
  },
};

module.exports = nextConfig;
