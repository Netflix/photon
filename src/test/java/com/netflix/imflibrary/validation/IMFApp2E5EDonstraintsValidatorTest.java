package com.netflix.imflibrary.validation;

import com.netflix.imflibrary.IMFErrorLogger;
import com.netflix.imflibrary.IMFErrorLoggerImpl;
import com.netflix.imflibrary.RESTfulInterfaces.IMPValidator;
import com.netflix.imflibrary.st2067_2.IMFCompositionPlaylist;
import com.netflix.imflibrary.st2067_2.CoreConstraints;
import org.testng.Assert;
import org.testng.annotations.Test;
import testUtils.TestHelper;

import java.io.IOException;
import java.nio.file.Path;

@Test(groups = "unit")
public class IMFApp2E5EDonstraintsValidatorTest
{

    @Test
    public void InvalidCPL_BadPrecinctSize() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E5ED/CPL_ASC-STEM2_HTJ2K_12BIT_LOSSLESS.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertTrue(imfCompositionPlaylist.getApplicationIdSet().contains(IMFApp2E5EDConstraintsValidator.applicationIdentification));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void ValidCPL_BadPrecinctSize() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E5ED/CPL_ASC-STEM2_J2K_12BIT_LOSSLESS.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertTrue(imfCompositionPlaylist.getApplicationIdSet().contains(IMFApp2E5EDConstraintsValidator.applicationIdentification));

        Assert.assertEquals(logger.getErrors().size(), 0);
    }

    /**
     * Vertical (portrait) 2160x3840 image essence signaled with the 8K IMF Single Tile Lossy Profile.
     * ISO/IEC 15444-1:2024 Table A.51 limits the 8K IMF profile only by upper bounds
     *  (Xsiz <= 8192, Ysiz <= 6224), so this resolution is permitted.
     */
    @Test
    public void VerticalUHD8KProfileResolutionIsSupported() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E5ED/CPL_vertical_UHD_IMF_Profile_8k_adfefa60-9dc2-4ec4-a878-6bb75809a58e.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        logger.getErrors().forEach(e -> System.out.println(e.getErrorDescription()));
        Assert.assertTrue(logger.getErrors().stream()
                .noneMatch(e -> e.getErrorDescription().contains("does not support image resolution")));
        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("may not be supported")));
    }

    /**
     * Vertical (portrait) 2160x3840 image essence signaled with the 4K IMF Single Tile Lossy Profile.
     * The resolution exceeds both the max permitted height of App #2E 5th edition (Table 5 of ST 2067-21),
     * and the max permitted height of the J2K Profile (Ysiz <= 3112).
     */
    @Test
    public void VerticalUHD4KProfileResolutionIsNotSupported() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E5ED/CPL_vertical_UHD_IMF_Profile_4k_dd542fb5-ca0b-4f42-8865-06256a99d702.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        logger.getErrors().forEach(e -> System.out.println(e.getErrorDescription()));
        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("does not support image resolution")));
        // 2160x3840 is a permitted image characteristic in the 5th edition (Table 2, 8192x6224 column),
        // so only the J2K profile resolution check is expected to fail.
        Assert.assertTrue(logger.getErrors().stream()
                .noneMatch(e -> e.getErrorDescription().contains("Invalid combination")));
    }

    /**
     * Vertical 1080x1920 image essence signaled with the 4K IMF Single Tile Lossy Profile: within the profile's
     * upper bounds, so it is accepted, but flagged as potentially unsupported by implementations.
     */
    @Test
    public void VerticalHD4KProfileResolutionIsSupported() throws IOException
    {
        IMFErrorLogger logger = validate("TestIMP/Application2E5ED/CPL_vertical_HD_IMF_Profile_4k_6b94b30f-151c-4ab9-9386-c4ce9658766a.xml");

        Assert.assertTrue(logger.getErrors().stream()
                .noneMatch(e -> e.getErrorDescription().contains("does not support image resolution")));
        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("may not be supported")));
    }

    /**
     * 3840x2160 with the 4K IMF Single Tile Lossy Profile is squarely within the profile's range:
     * neither an error nor a warning is expected.
     */
    @Test
    public void UHD4KProfileResolutionHasNoResolutionIssues() throws IOException
    {
        IMFErrorLogger logger = validate("TestIMP/Application2E5ED/CPL_UHD_IMF_Profile_4k_9ac341d0-bcfd-4790-b0af-f00d796792a5.xml");

        Assert.assertTrue(logger.getErrors().stream()
                .noneMatch(e -> e.getErrorDescription().contains("does not support image resolution")
                        || e.getErrorDescription().contains("may not be supported")));
    }

    /**
     * 8192x4320 with the 8K IMF Single Tile Lossy Profile is at the maximum width of the profile:
     * neither an error nor a warning is expected.
     */
    @Test
    public void Max8KProfileResolutionHasNoResolutionIssues() throws IOException
    {
        IMFErrorLogger logger = validate("TestIMP/Application2E5ED/CPL_8K_IMF_Profile_8k_ca2f889f-7065-43f8-a192-cab55504274e.xml");

        Assert.assertTrue(logger.getErrors().stream()
                .noneMatch(e -> e.getErrorDescription().contains("does not support image resolution")
                        || e.getErrorDescription().contains("may not be supported")));
    }

    /**
     * 8200x4320 with the 8K IMF Single Tile Lossy Profile exceeds the maximum width (8192) of the profile.
     */
    @Test
    public void Oversize8KProfileResolutionIsNotSupported() throws IOException
    {
        IMFErrorLogger logger = validate("TestIMP/Application2E5ED/CPL_oversize_IMF_Profile_8k_e18b036f-6e31-4a45-8edc-4e52ae379c96.xml");

        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("does not support image resolution")));
    }

    private static IMFErrorLogger validate(String resource) throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath(resource);
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        logger.getErrors().forEach(e -> System.out.println(e.getErrorDescription()));
        return logger;
    }
}
