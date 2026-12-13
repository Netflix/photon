package com.netflix.imflibrary.validation;

import com.netflix.imflibrary.IMFErrorLogger;
import com.netflix.imflibrary.IMFErrorLoggerImpl;
import com.netflix.imflibrary.RESTfulInterfaces.IMPValidator;
import com.netflix.imflibrary.st2067_2.IMFCompositionPlaylist;
import org.testng.Assert;
import org.testng.annotations.Test;
import testUtils.TestHelper;

import java.io.IOException;
import java.nio.file.Path;

@Test(groups = "unit")
public class IMFApp2E2020ConstraintsValidatorTest
{

    @Test
    public void ValidCPL() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2020/CPL_46154ef9-7b54-45eb-a85c-00efcb0d47a7.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        /* Make sure its 2020 core constraints */
        Assert.assertEquals(imfCompositionPlaylist.getCoreConstraintsSchema(), "http://www.smpte-ra.org/ns/2067-2/2020");

        logger.getErrors().forEach(e -> {System.out.println(e.getErrorDescription());});
        // Two "should be present" warnings: the IAB soundfield descriptors carry no MCA Content / MCA Use Class
        // (SMPTE ST 2067-201:2026, 5.10.3).
        Assert.assertEquals(logger.getErrors().size(), 2);
    }

    @Test
    public void InvalidCPLBadJ2kProfile_01() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2020/CPL_46154ef9-7b54-45eb-a85c-00efcb0d47a7_2k_j2k_profile.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void InvalidCPLBadJ2kProfile_02() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2020/CPL_46154ef9-7b54-45eb-a85c-00efcb0d47a7_8k_j2k_profile.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void InvalidCPLBadJ2kProfile_03() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2020/CPL_46154ef9-7b54-45eb-a85c-00efcb0d47a7_ht_j2k_profile.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void InvalidCPLBadJ2kProfile_04() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2020/CPL_46154ef9-7b54-45eb-a85c-00efcb0d47a7_HD_resolution.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void InvalidCPLBadJ2kProfile_05() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2020/CPL_46154ef9-7b54-45eb-a85c-00efcb0d47a7_DCI4k_bcp.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    @Test
    public void InvalidCPLBadPictureCompression() throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath("TestIMP/Application2E2020/CPL_46154ef9-7b54-45eb-a85c-00efcb0d47a7_vc5_picture_coding.xml");
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        Assert.assertNotEquals(logger.getErrors().size(), 0);
    }

    /**
     * Vertical 1080x1920 image essence signaled with the 4K IMF Single Tile Lossy Profile: within the profile's
     * upper bounds, so it is accepted, but flagged as potentially unsupported by implementations.
     */
    @Test
    public void VerticalHD4KProfileResolutionIsSupported() throws IOException
    {
        IMFErrorLogger logger = validate("TestIMP/Application2E2020/CPL_vertical_HD_IMF_Profile_4k_63c1d0ee-969a-474d-8ae9-3ee9a1c85266.xml");

        Assert.assertTrue(logger.getErrors().stream()
                .noneMatch(e -> e.getErrorDescription().contains("does not support image resolution")));
        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("may not be supported")));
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
